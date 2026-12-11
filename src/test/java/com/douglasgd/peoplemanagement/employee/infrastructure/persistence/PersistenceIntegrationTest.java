package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.douglasgd.peoplemanagement.TestcontainersConfiguration;
import com.douglasgd.peoplemanagement.department.application.port.in.CreateDepartmentUseCase;
import com.douglasgd.peoplemanagement.department.application.command.CreateDepartmentCommand;
import com.douglasgd.peoplemanagement.employee.application.command.CreateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.command.DeactivateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.port.in.CreateEmployeeUseCase;
import com.douglasgd.peoplemanagement.employee.application.port.in.DeactivateEmployeeUseCase;
import com.douglasgd.peoplemanagement.employee.application.port.in.SearchEmployeesUseCase;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeOutboxPort;
import com.douglasgd.peoplemanagement.employee.application.query.PageRequest;
import com.douglasgd.peoplemanagement.employee.application.query.SearchEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeeResult;
import com.douglasgd.peoplemanagement.employee.domain.model.Employee;
import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.position.application.command.CreatePositionCommand;
import com.douglasgd.peoplemanagement.position.application.port.in.CreatePositionUseCase;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.shared.application.exception.BusinessConflictException;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.dao.DataIntegrityViolationException;

@Import({TestcontainersConfiguration.class, PersistenceIntegrationTest.OutboxFailureConfiguration.class})
@SpringBootTest(properties = "people-management.messaging.enabled=false")
class PersistenceIntegrationTest {

    @Autowired
    private CreateDepartmentUseCase createDepartmentUseCase;

    @Autowired
    private CreatePositionUseCase createPositionUseCase;

    @Autowired
    private CreateEmployeeUseCase createEmployeeUseCase;

    @Autowired
    private DeactivateEmployeeUseCase deactivateEmployeeUseCase;

    @Autowired
    private SearchEmployeesUseCase searchEmployeesUseCase;

    @Autowired
    private EmployeeJpaRepository employeeRepository;

    @Autowired
    private TransactionRunner transactionRunner;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetOutboxFailure() {
        OutboxFailureConfiguration.FAIL_AFTER_STORE.set(false);
    }

    @Test
    void shouldApplyAllFlywayMigrationsIncludingAuditStructures() {
        assertEquals("departments", jdbcTemplate.queryForObject("SELECT to_regclass('departments')", String.class));
        assertEquals("outbox_events", jdbcTemplate.queryForObject("SELECT to_regclass('outbox_events')", String.class));
        assertEquals("employees_log", jdbcTemplate.queryForObject("SELECT to_regclass('employees_log')", String.class));
        assertEquals("employee_events_log", jdbcTemplate.queryForObject("SELECT to_regclass('employee_events_log')", String.class));
    }

    @Test
    void shouldEnforceApprovedUniquenessRulesInPostgreSql() {
        String suffix = UUID.randomUUID().toString();
        createDepartmentUseCase.execute(new CreateDepartmentCommand("People " + suffix, "CC-" + suffix));
        assertThrows(BusinessConflictException.class,
                () -> createDepartmentUseCase.execute(new CreateDepartmentCommand("people " + suffix, "CC-OTHER-" + suffix)));

        createPositionUseCase.execute(new CreatePositionCommand("Engineer " + suffix, PositionLevel.SENIOR));
        createPositionUseCase.execute(new CreatePositionCommand("engineer " + suffix, PositionLevel.SENIOR));
        assertThrows(BusinessConflictException.class,
                () -> createPositionUseCase.execute(new CreatePositionCommand("Engineer " + suffix, PositionLevel.SENIOR)));
    }

    @Test
    void shouldEnforceEmailUniquenessAndReferencesInPostgreSql() {
        References references = references();
        EmployeeResult employee = createEmployeeUseCase.execute(new CreateEmployeeCommand(
                "Database", uniqueEmail(), references.departmentId(), references.positionId()));
        Timestamp now = Timestamp.from(Instant.now());

        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO employees (id, name, email, department_id, position_id, status, created_at, updated_at, version) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), "Duplicate", employee.email(), references.departmentId().value(),
                references.positionId().value(), "ACTIVE", now, now, 0L));
        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO employees (id, name, email, department_id, position_id, status, created_at, updated_at, version) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), "Missing reference", uniqueEmail(), UUID.randomUUID(), references.positionId().value(),
                "ACTIVE", now, now, 0L));
    }

    @Test
    void shouldPersistEmployeeAndOutboxEventWithPersistedVersionAndCorrelation() {
        References references = references();

        EmployeeResult employee = createEmployeeUseCase.execute(new CreateEmployeeCommand(
                "Alice", uniqueEmail(), references.departmentId(), references.positionId()));

        OutboxRow outbox = jdbcTemplate.queryForObject(
                "SELECT id, aggregate_id, aggregate_version, correlation_id, status, "
                        + "payload ->> 'eventId' AS payload_event_id, payload ->> 'source' AS payload_source, "
                        + "payload ->> 'aggregateVersion' AS payload_aggregate_version "
                        + "FROM outbox_events WHERE aggregate_id = ? AND topic = 'people-management.employee.events.v1'",
                (resultSet, rowNumber) -> new OutboxRow(
                        UUID.fromString(resultSet.getString("id")),
                        UUID.fromString(resultSet.getString("aggregate_id")),
                        resultSet.getLong("aggregate_version"),
                        UUID.fromString(resultSet.getString("correlation_id")),
                        resultSet.getString("status"),
                        UUID.fromString(resultSet.getString("payload_event_id")),
                        resultSet.getString("payload_source"),
                        resultSet.getLong("payload_aggregate_version")),
                employee.id().value());

        assertNotNull(outbox.id());
        assertEquals(employee.id().value(), outbox.aggregateId());
        assertEquals(persistedEmployeeVersion(employee.id().value()), outbox.aggregateVersion());
        assertNotNull(outbox.correlationId());
        assertEquals("PENDING", outbox.status());
        assertEquals(outbox.id(), outbox.payloadEventId());
        assertEquals("employee", outbox.payloadSource());
        assertEquals(outbox.aggregateVersion(), outbox.payloadAggregateVersion());
    }

    @Test
    void shouldRollBackEmployeeAndOutboxTogetherWhenOutboxStoreFails() {
        References references = references();
        long employeeCount = count("employees");
        long outboxCount = count("outbox_events");
        OutboxFailureConfiguration.FAIL_AFTER_STORE.set(true);

        assertThrows(IllegalStateException.class, () -> createEmployeeUseCase.execute(new CreateEmployeeCommand(
                "Rollback", uniqueEmail(), references.departmentId(), references.positionId())));

        assertEquals(employeeCount, count("employees"));
        assertEquals(outboxCount, count("outbox_events"));
    }

    @Test
    void shouldPersistOneStatusChangeAndOutboxEventForIdempotentDeactivation() {
        References references = references();
        EmployeeResult employee = createEmployeeUseCase.execute(new CreateEmployeeCommand(
                "Inactive", uniqueEmail(), references.departmentId(), references.positionId()));
        long businessOutboxCountBeforeDeactivation = countOutboxEvents("people-management.employee.events.v1");
        long auditOutboxCountBeforeDeactivation = countOutboxEvents("people-management.audit.records.v1");

        deactivateEmployeeUseCase.execute(new DeactivateEmployeeCommand(employee.id()));
        long versionAfterFirstDeactivation = persistedEmployeeVersion(employee.id().value());
        deactivateEmployeeUseCase.execute(new DeactivateEmployeeCommand(employee.id()));

        assertEquals(businessOutboxCountBeforeDeactivation + 1,
                countOutboxEvents("people-management.employee.events.v1"));
        assertEquals(auditOutboxCountBeforeDeactivation + 1,
                countOutboxEvents("people-management.audit.records.v1"));
        assertEquals(versionAfterFirstDeactivation, persistedEmployeeVersion(employee.id().value()));
    }

    @Test
    void shouldApplyFiltersPaginationAndDeterministicOrdering() {
        References references = references();
        createEmployeeUseCase.execute(new CreateEmployeeCommand("Alice", uniqueEmail(), references.departmentId(), references.positionId()));
        createEmployeeUseCase.execute(new CreateEmployeeCommand("Alice", uniqueEmail(), references.departmentId(), references.positionId()));

        EmployeePage result = searchEmployeesUseCase.execute(new SearchEmployeesQuery(
                "People " + references.suffix(), references.departmentId(), references.positionId(), EmployeeStatus.ACTIVE,
                null, "Alice", new PageRequest(0, 10,
                        com.douglasgd.peoplemanagement.employee.application.query.EmployeeSortField.NAME,
                        com.douglasgd.peoplemanagement.employee.application.query.SortDirection.ASC)));

        assertEquals(2, result.totalElements());
        assertEquals(2, result.content().size());
        assertEquals(
                result.content().stream().map(value -> value.id().value().toString()).sorted().toList(),
                result.content().stream().map(value -> value.id().value().toString()).toList());
    }

    @Test
    void shouldDetectOptimisticLockingConflict() {
        References references = references();
        EmployeeResult employee = createEmployeeUseCase.execute(new CreateEmployeeCommand(
                "Concurrent", uniqueEmail(), references.departmentId(), references.positionId()));
        EmployeeJpaEntity stale = transactionRunner.execute(
                () -> employeeRepository.findById(employee.id().value()).orElseThrow());

        transactionRunner.execute(() -> {
            EmployeeJpaEntity current = employeeRepository.findById(employee.id().value()).orElseThrow();
            Employee updated = current.toDomain();
            updated.deactivate(Instant.now());
            current.updateFrom(updated);
            employeeRepository.flush();
            return null;
        });

        Employee staleUpdate = stale.toDomain();
        staleUpdate.deactivate(Instant.now());
        stale.updateFrom(staleUpdate);

        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> transactionRunner.execute(() -> employeeRepository.saveAndFlush(stale)));
    }

    private References references() {
        String suffix = UUID.randomUUID().toString();
        DepartmentId departmentId = createDepartmentUseCase.execute(
                new CreateDepartmentCommand("People " + suffix, "CC-" + suffix)).id();
        PositionId positionId = createPositionUseCase.execute(
                new CreatePositionCommand("Engineer " + suffix, PositionLevel.SENIOR)).id();
        return new References(suffix, departmentId, positionId);
    }

    private String uniqueEmail() {
        return "employee-" + UUID.randomUUID() + "@example.com";
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }

    private long countOutboxEvents(String topic) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM outbox_events WHERE topic = ?", Long.class, topic);
    }

    private long persistedEmployeeVersion(UUID employeeId) {
        return jdbcTemplate.queryForObject("SELECT version FROM employees WHERE id = ?", Long.class, employeeId);
    }

    private record References(String suffix, DepartmentId departmentId, PositionId positionId) {
    }

    private record OutboxRow(
            UUID id,
            UUID aggregateId,
            long aggregateVersion,
            UUID correlationId,
            String status,
            UUID payloadEventId,
            String payloadSource,
            long payloadAggregateVersion) {
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class OutboxFailureConfiguration {
        private static final AtomicBoolean FAIL_AFTER_STORE = new AtomicBoolean();

        @Bean
        @Primary
        EmployeeOutboxPort transactionAwareOutbox(EmployeeOutboxPersistenceAdapter delegate) {
            return (events, correlationId) -> {
                delegate.store(events, correlationId);
                if (FAIL_AFTER_STORE.get()) {
                    throw new IllegalStateException("Synthetic Outbox failure.");
                }
            };
        }
    }
}
