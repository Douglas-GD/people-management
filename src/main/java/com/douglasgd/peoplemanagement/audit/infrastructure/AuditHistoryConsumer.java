package com.douglasgd.peoplemanagement.audit.infrastructure;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.EventEnvelope;
import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.ProcessedEventStore;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Persists immutable snapshots received from the audit topic without reading current business tables. */
@Component
@ConditionalOnProperty(prefix = "people-management.messaging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuditHistoryConsumer {
    private static final String GROUP = "people-management-audit";
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed JSON mapper collaborator.")
    private final JsonMapper jsonMapper;
    private final ProcessedEventStore processedEvents;
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed JDBC collaborator.")
    private final JdbcTemplate jdbcTemplate;
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed transaction collaborator.")
    private final TransactionTemplate transactionTemplate;

    public AuditHistoryConsumer(JsonMapper jsonMapper, ProcessedEventStore processedEvents, JdbcTemplate jdbcTemplate,
            TransactionTemplate transactionTemplate) {
        this.jsonMapper = jsonMapper; this.processedEvents = processedEvents; this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = transactionTemplate;
    }

    @KafkaListener(topics = "people-management.audit.records.v1", groupId = GROUP)
    public void consume(String message) {
        EventEnvelope envelope = parse(message);
        transactionTemplate.execute(status -> {
            if (processedEvents.markIfNew(GROUP, envelope.eventId(), Instant.now())) {
                persist(envelope);
            }
            return null;
        });
    }

    private void persist(EventEnvelope envelope) {
        JsonNode payload = envelope.payload();
        String entityType = payload.required("entityType").asString();
        String operation = payload.required("operation").asString();
        JsonNode snapshot = payload.required("snapshot");
        Instant now = Instant.now();
        switch (entityType) {
            case "Department" -> jdbcTemplate.update("""
                    INSERT INTO departments_log (id, original_id, event_id, operation, original_version, name, cost_center_code,
                    original_created_at, original_updated_at, occurred_at, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, UUID.randomUUID(), envelope.aggregateId(), envelope.eventId(), operation, envelope.aggregateVersion(),
                    snapshot.required("name").asString(), snapshot.required("costCenterCode").asString(),
                    timestamp(snapshot.required("createdAt")), timestamp(snapshot.required("updatedAt")),
                    Timestamp.from(envelope.occurredAt()), Timestamp.from(now), Timestamp.from(now));
            case "Position" -> jdbcTemplate.update("""
                    INSERT INTO positions_log (id, original_id, event_id, operation, original_version, title, level,
                    original_created_at, original_updated_at, occurred_at, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, UUID.randomUUID(), envelope.aggregateId(), envelope.eventId(), operation, envelope.aggregateVersion(),
                    snapshot.required("title").asString(), snapshot.required("level").asString(),
                    timestamp(snapshot.required("createdAt")), timestamp(snapshot.required("updatedAt")),
                    Timestamp.from(envelope.occurredAt()), Timestamp.from(now), Timestamp.from(now));
            case "Employee" -> jdbcTemplate.update("""
                    INSERT INTO employees_log (id, original_id, event_id, operation, original_version, name, email, department_id,
                    position_id, status, original_created_at, original_updated_at, occurred_at, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, UUID.randomUUID(), envelope.aggregateId(), envelope.eventId(), operation, envelope.aggregateVersion(),
                    snapshot.required("name").asString(), snapshot.required("email").asString(),
                    UUID.fromString(snapshot.required("departmentId").asString()), UUID.fromString(snapshot.required("positionId").asString()),
                    snapshot.required("status").asString(), timestamp(snapshot.required("createdAt")),
                    timestamp(snapshot.required("updatedAt")), Timestamp.from(envelope.occurredAt()), Timestamp.from(now), Timestamp.from(now));
            case "EmployeeEvent" -> jdbcTemplate.update("""
                    INSERT INTO employee_events_log (id, original_id, event_id, operation, original_event_id, employee_id, event_type,
                    event_version, aggregate_version, payload, correlation_id, original_created_at, original_updated_at, occurred_at,
                    created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS jsonb), ?, ?, ?, ?, ?, ?)
                    """, UUID.randomUUID(), envelope.aggregateId(), envelope.eventId(), operation,
                    UUID.fromString(snapshot.required("eventId").asString()), UUID.fromString(snapshot.required("employeeId").asString()),
                    snapshot.required("eventType").asString(), snapshot.required("eventVersion").asInt(),
                    snapshot.required("aggregateVersion").asLong(), snapshot.required("payload").asString(),
                    UUID.fromString(snapshot.required("correlationId").asString()),
                    timestamp(snapshot.required("createdAt")), timestamp(snapshot.required("updatedAt")),
                    Timestamp.from(envelope.occurredAt()), Timestamp.from(now), Timestamp.from(now));
            default -> throw new IllegalArgumentException("Unsupported audited entity type.");
        }
    }

    private static Timestamp timestamp(JsonNode value) {
        return Timestamp.from(Instant.parse(value.asString()));
    }

    private EventEnvelope parse(String message) {
        try { return EventEnvelope.from(jsonMapper.readTree(message)); }
        catch (JacksonException exception) { throw new IllegalArgumentException("Invalid audit event envelope.", exception); }
    }
}
