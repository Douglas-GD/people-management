package com.douglasgd.peoplemanagement.employee.domain.event;

import java.time.Instant;

/** A fact produced by the employee aggregate. */
public sealed interface EmployeeDomainEvent permits EmployeeCreatedEvent, EmployeeStatusChangedEvent {

    Instant occurredAt();
}
