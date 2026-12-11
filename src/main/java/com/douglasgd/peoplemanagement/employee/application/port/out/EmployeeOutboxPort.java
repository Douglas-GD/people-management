package com.douglasgd.peoplemanagement.employee.application.port.out;

import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import java.util.List;
import java.util.UUID;

/** Stores employee domain events in the transactional Outbox. */
public interface EmployeeOutboxPort {

    void store(List<EmployeeDomainEvent> events, UUID correlationId);
}
