package com.douglasgd.peoplemanagement.position.infrastructure.persistence;

import com.douglasgd.peoplemanagement.position.domain.model.Position;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "positions")
public class PositionJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PositionLevel level;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected PositionJpaEntity() {
    }

    private PositionJpaEntity(Position position) {
        id = position.id().value();
        title = position.title().value();
        level = position.level();
        createdAt = position.createdAt();
        updatedAt = position.updatedAt();
    }

    public static PositionJpaEntity from(Position position) {
        return new PositionJpaEntity(position);
    }

    public Position toDomain() {
        return Position.reconstitute(new PositionId(id), new PositionTitle(title), level, createdAt, updatedAt);
    }

    public UUID id() { return id; }
    public String title() { return title; }
    public PositionLevel level() { return level; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public long version() { return version; }
}
