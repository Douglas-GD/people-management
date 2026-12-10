package com.douglasgd.peoplemanagement.employee.domain.event;

import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import java.time.Instant;
import java.util.Objects;

/** Records an effective employee status transition. */
public record EmployeeStatusChangedEvent(
        EmployeeId employeeId,
        EmployeeStatus previousStatus,
        EmployeeStatus currentStatus,
        Instant occurredAt) implements EmployeeDomainEvent {

    public EmployeeStatusChangedEvent {
        Objects.requireNonNull(employeeId, "Employee id must be provided.");
        Objects.requireNonNull(previousStatus, "Previous employee status must be provided.");
        Objects.requireNonNull(currentStatus, "Current employee status must be provided.");
        Objects.requireNonNull(occurredAt, "Event time must be provided.");
        if (previousStatus != EmployeeStatus.ACTIVE || currentStatus != EmployeeStatus.INACTIVE) {
            throw new IllegalArgumentException("Employee status event must represent an active to inactive transition.");
        }
    }
}
