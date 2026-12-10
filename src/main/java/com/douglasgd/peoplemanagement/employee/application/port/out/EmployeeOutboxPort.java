package com.douglasgd.peoplemanagement.employee.application.port.out;

import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import java.util.List;

/** Stores employee domain events in the transactional Outbox. */
public interface EmployeeOutboxPort {

    void store(List<EmployeeDomainEvent> events);
}
