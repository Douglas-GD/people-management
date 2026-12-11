package com.douglasgd.peoplemanagement.employee.domain.event;

import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;
import java.util.Objects;

/** Records the creation of an employee. */
public record EmployeeCreatedEvent(
        EmployeeId employeeId,
        DepartmentId departmentId,
        PositionId positionId,
        EmployeeStatus status,
        Instant occurredAt) implements EmployeeDomainEvent {

    public EmployeeCreatedEvent {
        Objects.requireNonNull(employeeId, "Employee id must be provided.");
        Objects.requireNonNull(departmentId, "Department id must be provided.");
        Objects.requireNonNull(positionId, "Position id must be provided.");
        Objects.requireNonNull(status, "Employee status must be provided.");
        Objects.requireNonNull(occurredAt, "Event time must be provided.");
        if (status != EmployeeStatus.ACTIVE) {
            throw new IllegalArgumentException("Employee creation event must have active status.");
        }
    }
}
