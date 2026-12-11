package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeOutboxPort;
import com.douglasgd.peoplemanagement.employee.domain.event.EmployeeDomainEvent;
import com.douglasgd.peoplemanagement.shared.infrastructure.persistence.PersistenceExceptionMapper;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeOutboxPersistenceAdapter implements EmployeeOutboxPort {

    private final EmployeeJpaRepository employeeRepository;
    private final OutboxEventJpaRepository outboxRepository;
    private final EmployeeOutboxEnvelopeSerializer envelopeSerializer;
    public EmployeeOutboxPersistenceAdapter(
            EmployeeJpaRepository employeeRepository,
            OutboxEventJpaRepository outboxRepository,
            EmployeeOutboxEnvelopeSerializer envelopeSerializer) {
        this.employeeRepository = employeeRepository;
        this.outboxRepository = outboxRepository;
        this.envelopeSerializer = envelopeSerializer;
    }

    @Override
    public void store(List<EmployeeDomainEvent> events, UUID correlationId) {
        List<OutboxEventJpaEntity> outboxEvents = events.stream()
                .map(event -> toOutboxEvent(event, correlationId))
                .toList();
        try {
            outboxRepository.saveAllAndFlush(outboxEvents);
        } catch (RuntimeException exception) {
            throw PersistenceExceptionMapper.map(exception);
        }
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
