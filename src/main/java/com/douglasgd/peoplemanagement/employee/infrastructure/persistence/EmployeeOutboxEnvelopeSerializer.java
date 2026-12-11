package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeCreatedEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeStatusChangedEvent;
import java.util.UUID;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/** Serializes the approved employee integration-event envelope for the transactional Outbox. */
@Component
public class EmployeeOutboxEnvelopeSerializer {

    private static final int EVENT_VERSION = 1;
    private static final String SOURCE = "employee";
    private static final String AGGREGATE_TYPE = "Employee";

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed JSON mapper collaborator.")
    private final JsonMapper jsonMapper;

    public EmployeeOutboxEnvelopeSerializer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String serialize(EmployeeDomainEvent event, UUID eventId, long aggregateVersion, UUID correlationId) {
        OutboxEnvelope envelope = new OutboxEnvelope(
                eventId,
                event.getClass().getSimpleName(),
                EVENT_VERSION,
                SOURCE,
                AGGREGATE_TYPE,
                employeeId(event),
                aggregateVersion,
                event.occurredAt().toString(),
                correlationId,
                null,
                eventPayload(event));
        try {
            return jsonMapper.writeValueAsString(envelope);
        } catch (JacksonException exception) {
            throw new IllegalStateException("Outbox event envelope could not be serialized.", exception);
        }
    }

    static UUID employeeId(EmployeeDomainEvent event) {
        if (event instanceof EmployeeCreatedEvent createdEvent) {
            return createdEvent.employeeId().value();
        }
        if (event instanceof EmployeeStatusChangedEvent statusChangedEvent) {
            return statusChangedEvent.employeeId().value();
        }
        throw new IllegalArgumentException("Unsupported employee domain event.");
    }

    private static Object eventPayload(EmployeeDomainEvent event) {
        if (event instanceof EmployeeCreatedEvent createdEvent) {
            return new EmployeeCreatedPayload(
                    createdEvent.employeeId().value(),
                    createdEvent.departmentId().value(),
                    createdEvent.positionId().value(),
                    createdEvent.status().name());
        }
        if (event instanceof EmployeeStatusChangedEvent statusChangedEvent) {
            return new EmployeeStatusChangedPayload(
                    statusChangedEvent.employeeId().value(),
                    statusChangedEvent.previousStatus().name(),
                    statusChangedEvent.currentStatus().name());
        }
        throw new IllegalArgumentException("Unsupported employee domain event.");
    }

    private record OutboxEnvelope(
            UUID eventId,
            String eventType,
            int eventVersion,
            String source,
            String aggregateType,
            UUID aggregateId,
            long aggregateVersion,
            String occurredAt,
            UUID correlationId,
            UUID causationId,
            Object payload) {
    }

    private record EmployeeCreatedPayload(UUID employeeId, UUID departmentId, UUID positionId, String status) {
    }

    private record EmployeeStatusChangedPayload(UUID employeeId, String previousStatus, String currentStatus) {
    }
}
