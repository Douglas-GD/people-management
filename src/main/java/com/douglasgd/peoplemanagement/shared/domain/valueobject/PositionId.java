package com.douglasgd.peoplemanagement.shared.domain.valueobject;

import java.util.UUID;

/** Identifies a position aggregate. */
public record PositionId(UUID value) {

    public PositionId {
        if (value == null) {
            throw new IllegalArgumentException("Position id must be provided.");
        }
    }
}
