package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeCreatedEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeStatusChangedEvent;
import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class EmployeeOutboxEnvelopeSerializerTest {

    private static final Instant OCCURRED_AT = Instant.parse("2026-12-10T20:00:00Z");
    private static final UUID EVENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID CORRELATION_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final EmployeeId EMPLOYEE_ID = new EmployeeId(UUID.fromString("00000000-0000-0000-0000-000000000003"));

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final EmployeeOutboxEnvelopeSerializer serializer = new EmployeeOutboxEnvelopeSerializer(jsonMapper);

    @Test
    void shouldSerializeCompleteEmployeeCreatedEnvelope() throws Exception {
        DepartmentId departmentId = new DepartmentId(UUID.fromString("00000000-0000-0000-0000-000000000004"));
        PositionId positionId = new PositionId(UUID.fromString("00000000-0000-0000-0000-000000000005"));
        EmployeeCreatedEvent event = new EmployeeCreatedEvent(
                EMPLOYEE_ID, departmentId, positionId, EmployeeStatus.ACTIVE, OCCURRED_AT);

        JsonNode envelope = jsonMapper.readTree(serializer.serialize(event, EVENT_ID, 7L, CORRELATION_ID));

        assertCommonEnvelope(envelope, "EmployeeCreatedEvent", 7L);
        assertEquals(EMPLOYEE_ID.value().toString(), envelope.path("payload").path("employeeId").asString());
        assertEquals(departmentId.value().toString(), envelope.path("payload").path("departmentId").asString());
        assertEquals(positionId.value().toString(), envelope.path("payload").path("positionId").asString());
        assertEquals("ACTIVE", envelope.path("payload").path("status").asString());
    }

    @Test
    void shouldSerializeCompleteEmployeeStatusChangedEnvelope() throws Exception {
        EmployeeStatusChangedEvent event = new EmployeeStatusChangedEvent(
                EMPLOYEE_ID, EmployeeStatus.ACTIVE, EmployeeStatus.INACTIVE, OCCURRED_AT);

        JsonNode envelope = jsonMapper.readTree(serializer.serialize(event, EVENT_ID, 8L, CORRELATION_ID));

        assertCommonEnvelope(envelope, "EmployeeStatusChangedEvent", 8L);
        assertEquals(EMPLOYEE_ID.value().toString(), envelope.path("payload").path("employeeId").asString());
        assertEquals("ACTIVE", envelope.path("payload").path("previousStatus").asString());
        assertEquals("INACTIVE", envelope.path("payload").path("currentStatus").asString());
    }

    private static void assertCommonEnvelope(JsonNode envelope, String eventType, long aggregateVersion) {
        assertEquals(EVENT_ID.toString(), envelope.path("eventId").asString());
        assertEquals(eventType, envelope.path("eventType").asString());
        assertEquals(1, envelope.path("eventVersion").asInt());
        assertEquals("employee", envelope.path("source").asString());
        assertEquals("Employee", envelope.path("aggregateType").asString());
        assertEquals(EMPLOYEE_ID.value().toString(), envelope.path("aggregateId").asString());
        assertEquals(aggregateVersion, envelope.path("aggregateVersion").asLong());
        assertEquals(OCCURRED_AT.toString(), envelope.path("occurredAt").asString());
        assertEquals(CORRELATION_ID.toString(), envelope.path("correlationId").asString());
        assertTrue(envelope.path("causationId").isNull());
        assertFalse(envelope.toString().contains("%"));
    }
}
