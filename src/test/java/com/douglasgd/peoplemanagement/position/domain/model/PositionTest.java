package com.douglasgd.peoplemanagement.position.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PositionTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-10T10:00:00Z");

    @Test
    void shouldCreatePositionWithAllowedLevelAndMatchingTimestamps() {
        Position position = Position.create(
                new PositionId(UUID.randomUUID()), new PositionTitle("Engineer"), PositionLevel.SENIOR, CREATED_AT);

        assertEquals(PositionLevel.SENIOR, position.level());
        assertEquals(CREATED_AT, position.createdAt());
        assertEquals(CREATED_AT, position.updatedAt());
    }

    @Test
    void shouldReconstitutePositionWithoutChangingItsState() {
        Instant updatedAt = CREATED_AT.plusSeconds(1);
        Position position = Position.reconstitute(
                new PositionId(UUID.randomUUID()),
                new PositionTitle("Engineer"),
                PositionLevel.MID_LEVEL,
                CREATED_AT,
                updatedAt);

        assertEquals(PositionLevel.MID_LEVEL, position.level());
        assertEquals(updatedAt, position.updatedAt());
    }

    @Test
    void shouldRejectPositionWithMissingLevelOrInconsistentTime() {
        assertThrows(IllegalArgumentException.class, () -> Position.create(
                new PositionId(UUID.randomUUID()), new PositionTitle("Engineer"), null, CREATED_AT));
        assertThrows(IllegalArgumentException.class, () -> Position.reconstitute(
                new PositionId(UUID.randomUUID()),
                new PositionTitle("Engineer"),
                PositionLevel.JUNIOR,
                CREATED_AT,
                CREATED_AT.minusSeconds(1)));
    }
}
