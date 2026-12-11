package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import com.douglasgd.peoplemanagement.audit.infrastructure.AuditOutboxWriter;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeOutboxPort;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeCreatedEvent;
import com.douglasgd.peoplemanagement.shared.infrastructure.persistence.PersistenceExceptionMapper;
import com.douglasgd.peoplemanagement.shared.infrastructure.outbox.OutboxEventJpaEntity;
import com.douglasgd.peoplemanagement.shared.infrastructure.outbox.OutboxEventJpaRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeOutboxPersistenceAdapter implements EmployeeOutboxPort {

    private final EmployeeJpaRepository employeeRepository;
    private final OutboxEventJpaRepository outboxRepository;
    private final EmployeeOutboxEnvelopeSerializer envelopeSerializer;
    private final AuditOutboxWriter auditOutboxWriter;
    public EmployeeOutboxPersistenceAdapter(
            EmployeeJpaRepository employeeRepository,
            OutboxEventJpaRepository outboxRepository,
            EmployeeOutboxEnvelopeSerializer envelopeSerializer,
            AuditOutboxWriter auditOutboxWriter) {
        this.employeeRepository = employeeRepository;
        this.outboxRepository = outboxRepository;
        this.envelopeSerializer = envelopeSerializer;
        this.auditOutboxWriter = auditOutboxWriter;
    }

    @Override
    public void store(List<EmployeeDomainEvent> events, UUID correlationId) {
        List<OutboxEventJpaEntity> outboxEvents = events.stream()
                .map(event -> toOutboxEvent(event, correlationId))
                .toList();
        try {
            outboxRepository.saveAllAndFlush(outboxEvents);
            events.forEach(event -> recordEmployeeAudit(event, correlationId));
        } catch (RuntimeException exception) {
            throw PersistenceExceptionMapper.map(exception);
        }
    }

    private void recordEmployeeAudit(EmployeeDomainEvent event, UUID correlationId) {
        EmployeeJpaEntity employee = employeeRepository.findById(EmployeeOutboxEnvelopeSerializer.employeeId(event))
                .orElseThrow(() -> new IllegalStateException("Employee must be persisted before its audit event."));
        String operation = event instanceof EmployeeCreatedEvent ? "INSERT" : "UPDATE";
        auditOutboxWriter.record("Employee", employee.id(), employee.version(), operation, employee.updatedAt(), correlationId,
                Map.of("id", employee.id(), "name", employee.name(), "email", employee.email(),
                        "departmentId", employee.departmentId(), "positionId", employee.positionId(),
                        "status", employee.status().name(), "createdAt", employee.createdAt(),
                        "updatedAt", employee.updatedAt(), "version", employee.version()));
    }

    private OutboxEventJpaEntity toOutboxEvent(EmployeeDomainEvent event, UUID correlationId) {
        UUID employeeId = EmployeeOutboxEnvelopeSerializer.employeeId(event);
        long aggregateVersion = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalStateException("Employee must be persisted before its Outbox event."))
                .version();
        UUID eventId = UUID.randomUUID();
        return new OutboxEventJpaEntity(
                eventId, employeeId, aggregateVersion, event.getClass().getSimpleName(),
                envelopeSerializer.serialize(event, eventId, aggregateVersion, correlationId),
                correlationId, event.occurredAt());
    }
}
