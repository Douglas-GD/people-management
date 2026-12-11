package com.douglasgd.peoplemanagement.employee.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.douglasgd.peoplemanagement.employee.application.command.CreateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.command.DeactivateEmployeeCommand;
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
import com.douglasgd.peoplemanagement.shared.application.exception.ResourceNotFoundException;
import com.douglasgd.peoplemanagement.shared.application.CountingTransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.ImmediateTransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.CorrelationIdProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.UuidGenerator;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmployeeApplicationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-10T10:00:00Z");
    private static final TransactionRunner TRANSACTION_RUNNER = new ImmediateTransactionRunner();
    private static final CurrentTimeProvider TIME_PROVIDER = () -> NOW;
    private static final UuidGenerator UUID_GENERATOR = () -> UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final CorrelationIdProvider CORRELATION_ID_PROVIDER =
            () -> UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Test
    void shouldCreateEmployeePersistItAndStoreItsEventInOutbox() {
        RecordingEmployeePersistencePort persistence = new RecordingEmployeePersistencePort(true, Optional.empty());
        RecordingOutboxPort outbox = new RecordingOutboxPort();
        CreateEmployeeService service = createEmployeeService(persistence, outbox, id -> true, id -> true);

        EmployeeResult result = service.execute(new CreateEmployeeCommand(
                "Alice", "ALICE@example.com", new DepartmentId(UUID.randomUUID()), new PositionId(UUID.randomUUID())));

        assertEquals("alice@example.com", result.email());
        assertEquals(1, persistence.savedEmployees.size());
        assertEquals(1, outbox.storedEvents.size());
        assertEquals(CORRELATION_ID_PROVIDER.next(), outbox.correlationIds.getFirst());
    }

    @Test
    void shouldRejectDuplicateEmailWithoutPersistenceOrOutboxWrites() {
        RecordingEmployeePersistencePort persistence = new RecordingEmployeePersistencePort(false, Optional.empty());
        RecordingOutboxPort outbox = new RecordingOutboxPort();
        CreateEmployeeService service = createEmployeeService(persistence, outbox, id -> true, id -> true);

        assertThrows(BusinessConflictException.class, () -> service.execute(new CreateEmployeeCommand(
                "Alice", "alice@example.com", new DepartmentId(UUID.randomUUID()), new PositionId(UUID.randomUUID()))));

        assertTrue(persistence.savedEmployees.isEmpty());
        assertTrue(outbox.storedEvents.isEmpty());
    }

    @Test
    void shouldRejectMissingReferenceWithoutPersistenceOrOutboxWrites() {
        RecordingEmployeePersistencePort persistence = new RecordingEmployeePersistencePort(true, Optional.empty());
        RecordingOutboxPort outbox = new RecordingOutboxPort();
        CreateEmployeeService service = createEmployeeService(persistence, outbox, id -> false, id -> true);

        assertThrows(InvalidReferenceException.class, () -> service.execute(new CreateEmployeeCommand(
                "Alice", "alice@example.com", new DepartmentId(UUID.randomUUID()), new PositionId(UUID.randomUUID()))));

        assertTrue(persistence.savedEmployees.isEmpty());
        assertTrue(outbox.storedEvents.isEmpty());
    }

    @Test
    void shouldRejectMissingPositionWithoutPersistenceOrOutboxWrites() {
        RecordingEmployeePersistencePort persistence = new RecordingEmployeePersistencePort(true, Optional.empty());
        RecordingOutboxPort outbox = new RecordingOutboxPort();
        CreateEmployeeService service = createEmployeeService(persistence, outbox, id -> true, id -> false);

        assertThrows(InvalidReferenceException.class, () -> service.execute(new CreateEmployeeCommand(
                "Alice", "alice@example.com", new DepartmentId(UUID.randomUUID()), new PositionId(UUID.randomUUID()))));

        assertTrue(persistence.savedEmployees.isEmpty());
        assertTrue(outbox.storedEvents.isEmpty());
    }

    @Test
    void shouldExecuteEmployeeCreationInsideTransactionRunner() {
        RecordingEmployeePersistencePort persistence = new RecordingEmployeePersistencePort(true, Optional.empty());
        RecordingOutboxPort outbox = new RecordingOutboxPort();
        CountingTransactionRunner transactionRunner = new CountingTransactionRunner();
        CreateEmployeeService service = new CreateEmployeeService(
                persistence, id -> true, id -> true, outbox, new EmployeeRegistrationPolicy(), UUID_GENERATOR,
                TIME_PROVIDER, CORRELATION_ID_PROVIDER, transactionRunner);

        service.execute(new CreateEmployeeCommand(
                "Alice", "alice@example.com", new DepartmentId(UUID.randomUUID()), new PositionId(UUID.randomUUID())));

        assertEquals(1, transactionRunner.executionCount());
    }

    @Test
    void shouldExecuteEmployeeDeactivationInsideTransactionRunner() {
        Employee employee = employee();
        employee.pullDomainEvents();
        CountingTransactionRunner transactionRunner = new CountingTransactionRunner();
        DeactivateEmployeeService service = new DeactivateEmployeeService(
                new RecordingEmployeePersistencePort(true, Optional.of(employee)), new RecordingOutboxPort(), TIME_PROVIDER,
                CORRELATION_ID_PROVIDER, transactionRunner);

        service.execute(new DeactivateEmployeeCommand(employee.id()));

        assertEquals(1, transactionRunner.executionCount());
    }

    @Test
    void shouldDeactivateActiveEmployeeAndStoreStatusChangeEvent() {
        Employee employee = employee();
        employee.pullDomainEvents();
        RecordingEmployeePersistencePort persistence = new RecordingEmployeePersistencePort(true, Optional.of(employee));
        RecordingOutboxPort outbox = new RecordingOutboxPort();
        DeactivateEmployeeService service = new DeactivateEmployeeService(
                persistence, outbox, TIME_PROVIDER, CORRELATION_ID_PROVIDER, TRANSACTION_RUNNER);

        service.execute(new DeactivateEmployeeCommand(employee.id()));

        assertFalse(employee.isActive());
        assertEquals(1, persistence.savedEmployees.size());
        assertEquals(1, outbox.storedEvents.size());
    }

    @Test
    void shouldNotPersistOrStoreEventsWhenEmployeeIsAlreadyInactive() {
        Employee employee = employee();
        employee.pullDomainEvents();
        employee.deactivate(NOW);
        employee.pullDomainEvents();
        RecordingEmployeePersistencePort persistence = new RecordingEmployeePersistencePort(true, Optional.of(employee));
        RecordingOutboxPort outbox = new RecordingOutboxPort();
        DeactivateEmployeeService service = new DeactivateEmployeeService(
                persistence, outbox, TIME_PROVIDER, CORRELATION_ID_PROVIDER, TRANSACTION_RUNNER);

        service.execute(new DeactivateEmployeeCommand(employee.id()));

        assertTrue(persistence.savedEmployees.isEmpty());
        assertTrue(outbox.storedEvents.isEmpty());
    }

    @Test
    void shouldDistinguishMissingEmployeeAsDirectResourceNotFound() {
        DeactivateEmployeeService service = new DeactivateEmployeeService(
                new RecordingEmployeePersistencePort(true, Optional.empty()), new RecordingOutboxPort(), TIME_PROVIDER,
                CORRELATION_ID_PROVIDER, TRANSACTION_RUNNER);

        assertThrows(ResourceNotFoundException.class,
                () -> service.execute(new DeactivateEmployeeCommand(new EmployeeId(UUID.randomUUID()))));
    }

    private static CreateEmployeeService createEmployeeService(
            RecordingEmployeePersistencePort persistence,
            RecordingOutboxPort outbox,
            DepartmentLookupPort departmentLookupPort,
            PositionLookupPort positionLookupPort) {
        return new CreateEmployeeService(
                persistence, departmentLookupPort, positionLookupPort, outbox, new EmployeeRegistrationPolicy(),
                UUID_GENERATOR, TIME_PROVIDER, CORRELATION_ID_PROVIDER, TRANSACTION_RUNNER);
    }

    private static Employee employee() {
        return Employee.create(
                new EmployeeId(UUID.randomUUID()), new EmployeeName("Alice"), new EmailAddress("alice@example.com"),
                new DepartmentId(UUID.randomUUID()), new PositionId(UUID.randomUUID()), NOW);
    }

    private static final class RecordingEmployeePersistencePort implements EmployeePersistencePort {
        private final boolean emailAvailable;
        private final Optional<Employee> employee;
        private final List<Employee> savedEmployees = new ArrayList<>();

        private RecordingEmployeePersistencePort(boolean emailAvailable, Optional<Employee> employee) {
            this.emailAvailable = emailAvailable;
            this.employee = employee;
        }

        @Override
        public boolean isEmailAvailable(EmailAddress email) {
            return emailAvailable;
        }

        @Override
        public Optional<Employee> findById(EmployeeId employeeId) {
            return employee;
        }

        @Override
        public void save(Employee employee) {
            savedEmployees.add(employee);
        }
    }

    private static final class RecordingOutboxPort implements EmployeeOutboxPort {
        private final List<EmployeeDomainEvent> storedEvents = new ArrayList<>();
        private final List<UUID> correlationIds = new ArrayList<>();

        @Override
        public void store(List<EmployeeDomainEvent> events, UUID correlationId) {
            storedEvents.addAll(events);
            correlationIds.add(correlationId);
        }
    }
}
