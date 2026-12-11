package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "employee_events")
public class EmployeeEventJpaEntity {
    @Id private UUID id;
    @Column(name = "event_id", nullable = false) private UUID eventId;
    @Column(name = "employee_id", nullable = false) private UUID employeeId;
    @Column(name = "event_type", nullable = false) private String eventType;
    @Column(name = "event_version", nullable = false) private int eventVersion;
    @Column(name = "aggregate_version", nullable = false) private long aggregateVersion;
    @JdbcTypeCode(SqlTypes.JSON) @Column(nullable = false, columnDefinition = "jsonb") private String payload;
    @Column(name = "correlation_id", nullable = false) private UUID correlationId;
    @Column(name = "occurred_at", nullable = false) private Instant occurredAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected EmployeeEventJpaEntity() { }

    public EmployeeEventJpaEntity(UUID eventId, UUID employeeId, String eventType, int eventVersion,
            long aggregateVersion, String payload, UUID correlationId, Instant occurredAt) {
        id = UUID.randomUUID(); this.eventId = eventId; this.employeeId = employeeId; this.eventType = eventType;
        this.eventVersion = eventVersion; this.aggregateVersion = aggregateVersion; this.payload = payload;
        this.correlationId = correlationId; this.occurredAt = occurredAt; createdAt = Instant.now(); updatedAt = createdAt;
    }
    public UUID id() { return id; }
    public UUID eventId() { return eventId; }
    public UUID employeeId() { return employeeId; }
    public String eventType() { return eventType; }
    public int eventVersion() { return eventVersion; }
    public long aggregateVersion() { return aggregateVersion; }
    public String payload() { return payload; }
    public UUID correlationId() { return correlationId; }
    public Instant occurredAt() { return occurredAt; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
