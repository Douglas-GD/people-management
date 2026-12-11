package com.douglasgd.peoplemanagement.position.domain.model;

import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;

/** The position aggregate. */
public final class Position {

    private final PositionId id;
    private final PositionTitle title;
    private final PositionLevel level;
    private final Instant createdAt;
    private final Instant updatedAt;

    private Position(
            PositionId id, PositionTitle title, PositionLevel level, Instant createdAt, Instant updatedAt) {
        this.id = required(id, "Position id must be provided.");
        this.title = required(title, "Position title must be provided.");
        this.level = required(level, "Position level must be provided.");
        this.createdAt = required(createdAt, "Position creation time must be provided.");
        this.updatedAt = required(updatedAt, "Position update time must be provided.");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Position update time must not precede creation time.");
        }
    }

    public static Position create(PositionId id, PositionTitle title, PositionLevel level, Instant occurredAt) {
        return new Position(id, title, level, occurredAt, occurredAt);
    }

    public static Position reconstitute(
            PositionId id, PositionTitle title, PositionLevel level, Instant createdAt, Instant updatedAt) {
        return new Position(id, title, level, createdAt, updatedAt);
    }

    public PositionId id() {
        return id;
    }

    public PositionTitle title() {
        return title;
    }

    public PositionLevel level() {
        return level;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    private static <T> T required(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
