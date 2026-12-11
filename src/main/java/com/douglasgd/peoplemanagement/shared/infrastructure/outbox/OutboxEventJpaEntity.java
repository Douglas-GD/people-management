package com.douglasgd.peoplemanagement.shared.infrastructure.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "outbox_events")
public class OutboxEventJpaEntity {

    @Id
    private UUID id;

    @Column(name = "aggregate_type", nullable = false, length = 100)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "aggregate_version", nullable = false)
    private long aggregateVersion;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "event_version", nullable = false)
    private int eventVersion;

    @Column(nullable = false, length = 100)
    private String source;

    @Column(nullable = false, length = 200)
    private String topic;

    @Column(name = "message_key", nullable = false, length = 200)
    private String messageKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "processing_started_at")
    private Instant processingStartedAt;

    @Column(name = "processing_token")
    private UUID processingToken;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "correlation_id", nullable = false)
    private UUID correlationId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "causation_id")
    private UUID causationId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OutboxEventJpaEntity() {
    }

    public OutboxEventJpaEntity(
            UUID id,
            UUID aggregateId,
            long aggregateVersion,
            String eventType,
            String payload,
            UUID correlationId,
            Instant occurredAt) {
        this.id = id;
        aggregateType = "Employee";
        this.aggregateId = aggregateId;
        this.aggregateVersion = aggregateVersion;
        this.eventType = eventType;
        eventVersion = 1;
        source = "employee";
        topic = "people-management.employee.events.v1";
        messageKey = aggregateId.toString();
        this.payload = payload;
        status = "PENDING";
        attempts = 0;
        nextAttemptAt = occurredAt;
        this.correlationId = correlationId;
        this.occurredAt = occurredAt;
        createdAt = occurredAt;
        updatedAt = occurredAt;
    }

    public OutboxEventJpaEntity(
            UUID id, String aggregateType, UUID aggregateId, long aggregateVersion, String eventType,
            String source, String topic, String messageKey, String payload, UUID correlationId, Instant occurredAt) {
        this.id = id;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.aggregateVersion = aggregateVersion;
        this.eventType = eventType;
        eventVersion = 1;
        this.source = source;
        this.topic = topic;
        this.messageKey = messageKey;
        this.payload = payload;
        status = "PENDING";
        attempts = 0;
        nextAttemptAt = occurredAt;
        this.correlationId = correlationId;
        this.occurredAt = occurredAt;
        createdAt = occurredAt;
        updatedAt = occurredAt;
    }

    public UUID id() {
        return id;
    }

    public UUID aggregateId() {
        return aggregateId;
    }

    public long aggregateVersion() {
        return aggregateVersion;
    }

    public String eventType() {
        return eventType;
    }

    public String payload() {
        return payload;
    }

    public UUID correlationId() {
        return correlationId;
    }

    public Instant occurredAt() {
        return occurredAt;
    }

    public String status() {
        return status;
    }

    public String aggregateType() { return aggregateType; }
    public String topic() { return topic; }
    public String messageKey() { return messageKey; }
    public int attempts() { return attempts; }
    public UUID processingToken() { return processingToken; }

    public void reserve(UUID token, Instant now) {
        status = "PROCESSING";
        processingToken = token;
        processingStartedAt = now;
        updatedAt = now;
    }
}
