package com.douglasgd.peoplemanagement.position.domain.service;

/** Validates an externally established uniqueness fact for a position. */
public final class PositionUniquenessPolicy {

    public void validate(boolean titleAndLevelAvailable) {
        if (!titleAndLevelAvailable) {
            throw new IllegalStateException("Position title and level are already in use.");
        }
    }
}
