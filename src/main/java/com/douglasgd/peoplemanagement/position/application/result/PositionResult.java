package com.douglasgd.peoplemanagement.position.application.result;

import com.douglasgd.peoplemanagement.position.domain.model.Position;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;

/** Application representation of a position. */
public record PositionResult(PositionId id, String title, PositionLevel level, Instant createdAt, Instant updatedAt) {

    public static PositionResult from(Position position) {
        return new PositionResult(
                position.id(), position.title().value(), position.level(), position.createdAt(), position.updatedAt());
    }
}
