package com.douglasgd.peoplemanagement.employee.infrastructure.messaging;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import com.douglasgd.peoplemanagement.audit.infrastructure.AuditOutboxWriter;
import com.douglasgd.peoplemanagement.employee.infrastructure.persistence.EmployeeEventJpaEntity;
import com.douglasgd.peoplemanagement.employee.infrastructure.persistence.EmployeeEventJpaRepository;
import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.EventEnvelope;
import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.ProcessedEventStore;
import java.time.Instant;
import java.util.Map;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(prefix = "people-management.messaging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EmployeeHistoryConsumer {
    private static final String GROUP = "people-management-employee-history";
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed JSON mapper collaborator.")
    private final JsonMapper jsonMapper;
    private final ProcessedEventStore processedEvents;
    private final EmployeeEventJpaRepository repository;
    private final AuditOutboxWriter auditOutboxWriter;
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed transaction collaborator.")
    private final TransactionTemplate transactionTemplate;

    public EmployeeHistoryConsumer(JsonMapper jsonMapper, ProcessedEventStore processedEvents,
            EmployeeEventJpaRepository repository, AuditOutboxWriter auditOutboxWriter, TransactionTemplate transactionTemplate) {
        this.jsonMapper = jsonMapper; this.processedEvents = processedEvents; this.repository = repository;
        this.auditOutboxWriter = auditOutboxWriter; this.transactionTemplate = transactionTemplate;
    }

    @KafkaListener(topics = "people-management.employee.events.v1", groupId = GROUP)
    public void consume(String message) {
        EventEnvelope envelope = parse(message);
        transactionTemplate.execute(status -> {
            if (processedEvents.markIfNew(GROUP, envelope.eventId(), Instant.now())) {
                EmployeeEventJpaEntity event = repository.saveAndFlush(new EmployeeEventJpaEntity(
                        envelope.eventId(), envelope.aggregateId(), envelope.eventType(), envelope.eventVersion(),
                        envelope.aggregateVersion(), message, envelope.correlationId(), envelope.occurredAt()));
                auditOutboxWriter.record("EmployeeEvent", event.id(), event.aggregateVersion(), "INSERT", event.createdAt(),
                        envelope.correlationId(), Map.ofEntries(Map.entry("id", event.id()), Map.entry("eventId", event.eventId()),
                                Map.entry("employeeId", event.employeeId()), Map.entry("eventType", event.eventType()),
                                Map.entry("eventVersion", event.eventVersion()), Map.entry("aggregateVersion", event.aggregateVersion()),
                                Map.entry("payload", event.payload()), Map.entry("correlationId", event.correlationId()),
                                Map.entry("occurredAt", event.occurredAt()), Map.entry("createdAt", event.createdAt()),
                                Map.entry("updatedAt", event.updatedAt())));
            }
            return null;
        });
    }

    private EventEnvelope parse(String message) {
        try { return EventEnvelope.from(jsonMapper.readTree(message)); }
        catch (JacksonException exception) { throw new IllegalArgumentException("Invalid employee event envelope.", exception); }
    }
}
