package com.douglasgd.peoplemanagement.audit.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class AuditOutboxEnvelopeSerializerTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final AuditOutboxEnvelopeSerializer serializer = new AuditOutboxEnvelopeSerializer(jsonMapper);

    @Test
    void shouldSerializeCompleteImmutableAuditSnapshotEnvelope() throws Exception {
        UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000010");
        UUID employeeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        UUID correlationId = UUID.fromString("00000000-0000-0000-0000-000000000012");
        Instant occurredAt = Instant.parse("2026-12-10T23:00:00Z");

        JsonNode envelope = jsonMapper.readTree(serializer.serialize(eventId, "Employee", employeeId, 4L, "UPDATE",
                occurredAt, correlationId, Map.of("id", employeeId, "status", "INACTIVE")));

        assertEquals(eventId.toString(), envelope.required("eventId").asString());
        assertEquals("RecordChangedEvent", envelope.required("eventType").asString());
        assertEquals(1, envelope.required("eventVersion").asInt());
        assertEquals("audit", envelope.required("source").asString());
        assertEquals("Employee", envelope.required("aggregateType").asString());
        assertEquals(employeeId.toString(), envelope.required("aggregateId").asString());
        assertEquals(4L, envelope.required("aggregateVersion").asLong());
        assertEquals(occurredAt.toString(), envelope.required("occurredAt").asString());
        assertEquals(correlationId.toString(), envelope.required("correlationId").asString());
        assertTrue(envelope.required("causationId").isNull());
        assertEquals("Employee", envelope.required("payload").required("entityType").asString());
        assertEquals("UPDATE", envelope.required("payload").required("operation").asString());
        assertEquals("INACTIVE", envelope.required("payload").required("snapshot").required("status").asString());
    }
}
