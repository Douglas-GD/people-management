package com.douglasgd.peoplemanagement.employee.domain.model;

import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeCreatedEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeStatusChangedEvent;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmailAddress;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmployeeName;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** The employee aggregate. */
public final class Employee {

    private final EmployeeId id;
    private final EmployeeName name;
    private final EmailAddress email;
    private final DepartmentId departmentId;
    private final PositionId positionId;
    private final Instant createdAt;
    private final List<EmployeeDomainEvent> domainEvents = new ArrayList<>();
    private EmployeeStatus status;
    private Instant updatedAt;

    private Employee(
            EmployeeId id,
            EmployeeName name,
            EmailAddress email,
            DepartmentId departmentId,
            PositionId positionId,
            EmployeeStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this.id = required(id, "Employee id must be provided.");
        this.name = required(name, "Employee name must be provided.");
        this.email = required(email, "Employee email must be provided.");
        this.departmentId = required(departmentId, "Department id must be provided.");
        this.positionId = required(positionId, "Position id must be provided.");
        this.status = required(status, "Employee status must be provided.");
        this.createdAt = required(createdAt, "Employee creation time must be provided.");
        this.updatedAt = required(updatedAt, "Employee update time must be provided.");
        validateTemporalConsistency();
    }

    public static Employee create(
            EmployeeId id,
            EmployeeName name,
            EmailAddress email,
            DepartmentId departmentId,
            PositionId positionId,
            Instant occurredAt) {
        Employee employee = new Employee(
                id, name, email, departmentId, positionId, EmployeeStatus.ACTIVE, occurredAt, occurredAt);
        employee.domainEvents.add(new EmployeeCreatedEvent(
                employee.id, employee.departmentId, employee.positionId, employee.status, occurredAt));
        return employee;
    }

    public static Employee reconstitute(
            EmployeeId id,
            EmployeeName name,
            EmailAddress email,
            DepartmentId departmentId,
            PositionId positionId,
            EmployeeStatus status,
            Instant createdAt,
            Instant updatedAt) {
        return new Employee(id, name, email, departmentId, positionId, status, createdAt, updatedAt);
    }

    public void deactivate(Instant deactivatedAt) {
        Instant effectiveAt = required(deactivatedAt, "Employee deactivation time must be provided.");
        if (status == EmployeeStatus.INACTIVE) {
            return;
        }
        if (effectiveAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException("Employee deactivation time must not precede the last update.");
        }

        EmployeeStatus previousStatus = status;
        status = EmployeeStatus.INACTIVE;
        updatedAt = effectiveAt;
        domainEvents.add(new EmployeeStatusChangedEvent(id, previousStatus, status, effectiveAt));
    }

    public boolean isActive() {
        return status == EmployeeStatus.ACTIVE;
    }

    public List<EmployeeDomainEvent> pullDomainEvents() {
        List<EmployeeDomainEvent> pendingEvents = List.copyOf(domainEvents);
        domainEvents.clear();
        return pendingEvents;
    }

    public EmployeeId id() {
        return id;
    }

    public EmployeeName name() {
        return name;
    }

    public EmailAddress email() {
        return email;
    }

    public DepartmentId departmentId() {
        return departmentId;
    }

    public PositionId positionId() {
        return positionId;
    }

    public EmployeeStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    private void validateTemporalConsistency() {
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Employee update time must not precede creation time.");
        }
    }

    private static <T> T required(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
