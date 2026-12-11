package com.douglasgd.peoplemanagement.employee.domain.event;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmployeeDomainEventTest {

    private static final Instant OCCURRED_AT = Instant.parse("2026-12-10T10:00:00Z");

    @Test
    void shouldAcceptEmployeeCreatedEventWithActiveStatus() {
        assertDoesNotThrow(() -> new EmployeeCreatedEvent(
                new EmployeeId(UUID.randomUUID()),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                EmployeeStatus.ACTIVE,
                OCCURRED_AT));
    }

    @Test
    void shouldRejectEmployeeCreatedEventWithInactiveStatus() {
        assertThrows(IllegalArgumentException.class, () -> new EmployeeCreatedEvent(
                new EmployeeId(UUID.randomUUID()),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                EmployeeStatus.INACTIVE,
                OCCURRED_AT));
    }

    @Test
    void shouldAcceptOnlyActiveToInactiveStatusChange() {
        assertDoesNotThrow(() -> new EmployeeStatusChangedEvent(
                new EmployeeId(UUID.randomUUID()), EmployeeStatus.ACTIVE, EmployeeStatus.INACTIVE, OCCURRED_AT));
    }

    @Test
    void shouldRejectInvalidStatusChangesDirectly() {
        assertInvalidStatusChange(EmployeeStatus.ACTIVE, EmployeeStatus.ACTIVE);
        assertInvalidStatusChange(EmployeeStatus.INACTIVE, EmployeeStatus.INACTIVE);
        assertInvalidStatusChange(EmployeeStatus.INACTIVE, EmployeeStatus.ACTIVE);
    }

    private static void assertInvalidStatusChange(EmployeeStatus previousStatus, EmployeeStatus currentStatus) {
        assertThrows(IllegalArgumentException.class, () -> new EmployeeStatusChangedEvent(
                new EmployeeId(UUID.randomUUID()), previousStatus, currentStatus, OCCURRED_AT));
    }
}
