package com.douglasgd.peoplemanagement.employee.infrastructure.messaging;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.EventEnvelope;
import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.ProcessedEventStore;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/** Emits correlation-safe operational logs without event payloads or personal data. */
@Component
@ConditionalOnProperty(prefix = "people-management.messaging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EmployeeEventLoggingConsumer {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmployeeEventLoggingConsumer.class);
    private static final String GROUP = "people-management-employee-logging";
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed JSON mapper collaborator.")
    private final JsonMapper jsonMapper;
    private final ProcessedEventStore processedEvents;
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed transaction collaborator.")
    private final TransactionTemplate transactionTemplate;

    public EmployeeEventLoggingConsumer(JsonMapper jsonMapper, ProcessedEventStore processedEvents,
            TransactionTemplate transactionTemplate) {
        this.jsonMapper = jsonMapper; this.processedEvents = processedEvents; this.transactionTemplate = transactionTemplate;
    }

    @KafkaListener(topics = "people-management.employee.events.v1", groupId = GROUP)
    public void consume(String message) {
        EventEnvelope envelope = parse(message);
        boolean first = transactionTemplate.execute(status -> processedEvents.markIfNew(GROUP, envelope.eventId(), Instant.now()));
        if (first) {
            LOGGER.info("employee_event_consumed eventId={} correlationId={} eventType={}", envelope.eventId(),
                    envelope.correlationId(), envelope.eventType());
        }
    }

    private EventEnvelope parse(String message) {
        try { return EventEnvelope.from(jsonMapper.readTree(message)); }
        catch (JacksonException exception) { throw new IllegalArgumentException("Invalid employee event envelope.", exception); }
    }
}
