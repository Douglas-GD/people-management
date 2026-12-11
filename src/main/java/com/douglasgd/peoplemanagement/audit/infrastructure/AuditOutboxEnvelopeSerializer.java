package com.douglasgd.peoplemanagement.audit.infrastructure;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/** Serializes immutable record snapshots for the approved audit topic. */
@Component
public class AuditOutboxEnvelopeSerializer {

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed JSON mapper collaborator.")
    private final JsonMapper jsonMapper;

    public AuditOutboxEnvelopeSerializer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String serialize(
            UUID eventId, String entityType, UUID entityId, long entityVersion, String operation,
            Instant occurredAt, UUID correlationId, Object snapshot) {
        try {
            return jsonMapper.writeValueAsString(new AuditEnvelope(
                    eventId, "RecordChangedEvent", 1, "audit", entityType, entityId, entityVersion,
                    occurredAt.toString(), correlationId, null,
                    new RecordChangedPayload(entityType, entityId, entityVersion, operation, snapshot)));
        } catch (JacksonException exception) {
            throw new IllegalStateException("Audit event envelope could not be serialized.", exception);
        }
    }

    private record AuditEnvelope(
            UUID eventId, String eventType, int eventVersion, String source, String aggregateType,
            UUID aggregateId, long aggregateVersion, String occurredAt, UUID correlationId,
            UUID causationId, RecordChangedPayload payload) {
    }

    private record RecordChangedPayload(
            String entityType, UUID entityId, long entityVersion, String operation, Object snapshot) {
    }
}
