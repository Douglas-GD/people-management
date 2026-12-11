package com.douglasgd.peoplemanagement.employee.application;

import com.douglasgd.peoplemanagement.employee.application.command.CreateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.port.in.CreateEmployeeUseCase;
import com.douglasgd.peoplemanagement.employee.application.port.out.DepartmentLookupPort;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeOutboxPort;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeePersistencePort;
import com.douglasgd.peoplemanagement.employee.application.port.out.PositionLookupPort;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeeResult;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import com.douglasgd.peoplemanagement.employee.domain.model.Employee;
import com.douglasgd.peoplemanagement.employee.domain.service.EmployeeRegistrationPolicy;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmailAddress;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmployeeName;
import com.douglasgd.peoplemanagement.shared.application.exception.BusinessConflictException;
import com.douglasgd.peoplemanagement.shared.application.exception.InvalidReferenceException;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.CorrelationIdProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.UuidGenerator;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import java.util.List;

/** Coordinates employee creation, persistence and Outbox recording. */
public final class CreateEmployeeService implements CreateEmployeeUseCase {

    private final EmployeePersistencePort employeePersistencePort;
    private final DepartmentLookupPort departmentLookupPort;
    private final PositionLookupPort positionLookupPort;
    private final EmployeeOutboxPort employeeOutboxPort;
    private final EmployeeRegistrationPolicy registrationPolicy;
    private final UuidGenerator uuidGenerator;
    private final CurrentTimeProvider currentTimeProvider;
    private final CorrelationIdProvider correlationIdProvider;
    private final TransactionRunner transactionRunner;

    public CreateEmployeeService(
            EmployeePersistencePort employeePersistencePort,
            DepartmentLookupPort departmentLookupPort,
            PositionLookupPort positionLookupPort,
            EmployeeOutboxPort employeeOutboxPort,
            EmployeeRegistrationPolicy registrationPolicy,
            UuidGenerator uuidGenerator,
            CurrentTimeProvider currentTimeProvider,
            CorrelationIdProvider correlationIdProvider,
            TransactionRunner transactionRunner) {
        this.employeePersistencePort = employeePersistencePort;
        this.departmentLookupPort = departmentLookupPort;
        this.positionLookupPort = positionLookupPort;
        this.employeeOutboxPort = employeeOutboxPort;
        this.registrationPolicy = registrationPolicy;
        this.uuidGenerator = uuidGenerator;
        this.currentTimeProvider = currentTimeProvider;
        this.correlationIdProvider = correlationIdProvider;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public EmployeeResult execute(CreateEmployeeCommand command) {
        return transactionRunner.execute(() -> {
            EmployeeName name = new EmployeeName(command.name());
            EmailAddress email = new EmailAddress(command.email());
            boolean emailAvailable = employeePersistencePort.isEmailAvailable(email);
            boolean departmentExists = departmentLookupPort.existsById(command.departmentId());
            boolean positionExists = positionLookupPort.existsById(command.positionId());
            validateRegistration(emailAvailable, departmentExists, positionExists);

            Employee employee = Employee.create(
                    new EmployeeId(uuidGenerator.next()), name, email, command.departmentId(), command.positionId(),
                    currentTimeProvider.now());
            employeePersistencePort.save(employee);
            List<EmployeeDomainEvent> events = employee.pullDomainEvents();
            employeeOutboxPort.store(events, correlationIdProvider.next());
            return EmployeeResult.from(employee);
        });
    }

    private void validateRegistration(boolean emailAvailable, boolean departmentExists, boolean positionExists) {
        try {
            registrationPolicy.validate(emailAvailable, departmentExists, positionExists);
        } catch (IllegalStateException exception) {
            if (!emailAvailable) {
                throw new BusinessConflictException(exception.getMessage());
            }
            throw new InvalidReferenceException(exception.getMessage());
        }
    }
}
