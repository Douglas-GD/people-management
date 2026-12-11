package com.douglasgd.peoplemanagement.audit.infrastructure;

import com.douglasgd.peoplemanagement.shared.infrastructure.outbox.OutboxEventJpaEntity;
import com.douglasgd.peoplemanagement.shared.infrastructure.outbox.OutboxEventJpaRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Records audit intent in the same database transaction as the audited record. */
@Component
public class AuditOutboxWriter {

    private final OutboxEventJpaRepository outboxRepository;
    private final AuditOutboxEnvelopeSerializer serializer;

    public AuditOutboxWriter(OutboxEventJpaRepository outboxRepository, AuditOutboxEnvelopeSerializer serializer) {
        this.outboxRepository = outboxRepository;
        this.serializer = serializer;
    }

    public void record(
            String entityType, UUID entityId, long entityVersion, String operation, Instant occurredAt,
            UUID correlationId, Object snapshot) {
        UUID eventId = UUID.randomUUID();
        outboxRepository.save(new OutboxEventJpaEntity(
                eventId, entityType, entityId, entityVersion, "RecordChangedEvent", "audit",
                "people-management.audit.records.v1", entityType + ":" + entityId,
                serializer.serialize(eventId, entityType, entityId, entityVersion, operation, occurredAt,
                        correlationId, snapshot), correlationId, occurredAt));
    }
}
