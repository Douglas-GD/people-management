package com.douglasgd.peoplemanagement.employee.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeCreatedEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeStatusChangedEvent;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmailAddress;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmployeeName;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmployeeTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-10T10:00:00Z");

    @Test
    void shouldCreateActiveEmployeeAndRegisterCreationEvent() {
        Employee employee = createEmployee();

        assertTrue(employee.isActive());
        assertEquals(EmployeeStatus.ACTIVE, employee.status());
        assertEquals(CREATED_AT, employee.createdAt());
        assertEquals(CREATED_AT, employee.updatedAt());
        assertEquals(List.of(new EmployeeCreatedEvent(
                employee.id(), employee.departmentId(), employee.positionId(), EmployeeStatus.ACTIVE, CREATED_AT)),
                employee.pullDomainEvents());
        assertTrue(employee.pullDomainEvents().isEmpty());
    }

    @Test
    void shouldDeactivateActiveEmployeeAndRegisterStatusChange() {
        Employee employee = createEmployee();
        employee.pullDomainEvents();
        Instant deactivatedAt = CREATED_AT.plusSeconds(30);

        employee.deactivate(deactivatedAt);

        assertFalse(employee.isActive());
        assertEquals(EmployeeStatus.INACTIVE, employee.status());
        assertEquals(CREATED_AT, employee.createdAt());
        assertEquals(deactivatedAt, employee.updatedAt());
        assertEquals(List.of(new EmployeeStatusChangedEvent(
                employee.id(), EmployeeStatus.ACTIVE, EmployeeStatus.INACTIVE, deactivatedAt)),
                employee.pullDomainEvents());
    }

    @Test
    void shouldKeepTimestampAndEventsUnchangedWhenDeactivationIsRepeated() {
        Employee employee = createEmployee();
        employee.pullDomainEvents();
        Instant deactivatedAt = CREATED_AT.plusSeconds(30);
        employee.deactivate(deactivatedAt);
        employee.pullDomainEvents();

        employee.deactivate(deactivatedAt.plusSeconds(30));

        assertEquals(deactivatedAt, employee.updatedAt());
        assertTrue(employee.pullDomainEvents().isEmpty());
    }

    @Test
    void shouldAllowDeactivationAtTheCurrentUpdateTimeButRejectTimeRegression() {
        Employee employee = createEmployee();
        employee.pullDomainEvents();

        employee.deactivate(CREATED_AT);
        assertEquals(CREATED_AT, employee.updatedAt());

        Employee reconstitutedEmployee = Employee.reconstitute(
                new EmployeeId(UUID.randomUUID()),
                new EmployeeName("Alice"),
                new EmailAddress("alice@example.com"),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                EmployeeStatus.ACTIVE,
                CREATED_AT,
                CREATED_AT.plusSeconds(10));

        assertThrows(IllegalArgumentException.class, () -> reconstitutedEmployee.deactivate(CREATED_AT));
    }

    @Test
    void shouldReconstituteEmployeeWithoutRegisteringEvents() {
        Employee employee = Employee.reconstitute(
                new EmployeeId(UUID.randomUUID()),
                new EmployeeName("Alice"),
                new EmailAddress("ALICE@EXAMPLE.COM"),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                EmployeeStatus.INACTIVE,
                CREATED_AT,
                CREATED_AT.plusSeconds(1));

        assertEquals("alice@example.com", employee.email().value());
        assertFalse(employee.isActive());
        assertTrue(employee.pullDomainEvents().isEmpty());
    }

    @Test
    void shouldRejectReconstitutionWithInvalidTemporalState() {
        assertThrows(IllegalArgumentException.class, () -> Employee.reconstitute(
                new EmployeeId(UUID.randomUUID()),
                new EmployeeName("Alice"),
                new EmailAddress("alice@example.com"),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                EmployeeStatus.ACTIVE,
                CREATED_AT,
                CREATED_AT.minusSeconds(1)));
    }

    @Test
    void shouldRejectMissingAggregateReferencesAndStatus() {
        assertThrows(IllegalArgumentException.class, () -> Employee.create(
                null,
                new EmployeeName("Alice"),
                new EmailAddress("alice@example.com"),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                CREATED_AT));
        assertThrows(IllegalArgumentException.class, () -> Employee.reconstitute(
                new EmployeeId(UUID.randomUUID()),
                new EmployeeName("Alice"),
                new EmailAddress("alice@example.com"),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                null,
                CREATED_AT,
                CREATED_AT));
    }

    private static Employee createEmployee() {
        return Employee.create(
                new EmployeeId(UUID.randomUUID()),
                new EmployeeName("Alice"),
                new EmailAddress("alice@example.com"),
                new DepartmentId(UUID.randomUUID()),
                new PositionId(UUID.randomUUID()),
                CREATED_AT);
    }
}
