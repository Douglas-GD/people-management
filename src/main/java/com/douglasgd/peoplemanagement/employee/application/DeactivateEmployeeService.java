package com.douglasgd.peoplemanagement.employee.application;

import com.douglasgd.peoplemanagement.employee.application.command.DeactivateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.port.in.DeactivateEmployeeUseCase;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeOutboxPort;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeePersistencePort;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeeResult;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import com.douglasgd.peoplemanagement.employee.domain.model.Employee;
import com.douglasgd.peoplemanagement.shared.application.exception.ResourceNotFoundException;
import com.douglasgd.peoplemanagement.shared.application.port.out.CorrelationIdProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import java.util.List;

/** Coordinates idempotent employee deactivation. */
public final class DeactivateEmployeeService implements DeactivateEmployeeUseCase {

    private final EmployeePersistencePort employeePersistencePort;
    private final EmployeeOutboxPort employeeOutboxPort;
    private final CurrentTimeProvider currentTimeProvider;
    private final CorrelationIdProvider correlationIdProvider;
    private final TransactionRunner transactionRunner;

    public DeactivateEmployeeService(
            EmployeePersistencePort employeePersistencePort,
            EmployeeOutboxPort employeeOutboxPort,
            CurrentTimeProvider currentTimeProvider,
            CorrelationIdProvider correlationIdProvider,
            TransactionRunner transactionRunner) {
        this.employeePersistencePort = employeePersistencePort;
        this.employeeOutboxPort = employeeOutboxPort;
        this.currentTimeProvider = currentTimeProvider;
        this.correlationIdProvider = correlationIdProvider;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public EmployeeResult execute(DeactivateEmployeeCommand command) {
        return transactionRunner.execute(() -> {
            Employee employee = employeePersistencePort.findById(command.employeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee was not found."));
            employee.deactivate(currentTimeProvider.now());
            List<EmployeeDomainEvent> events = employee.pullDomainEvents();
            if (!events.isEmpty()) {
                employeePersistencePort.save(employee);
                employeeOutboxPort.store(events, correlationIdProvider.next());
            }
            return EmployeeResult.from(employee);
        });
    }
}
