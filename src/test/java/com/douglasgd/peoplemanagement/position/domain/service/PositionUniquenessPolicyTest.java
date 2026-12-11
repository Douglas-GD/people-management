package com.douglasgd.peoplemanagement.position.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PositionUniquenessPolicyTest {

    private final PositionUniquenessPolicy policy = new PositionUniquenessPolicy();

    @Test
    void shouldAcceptAvailableTitleAndLevelCombination() {
        assertDoesNotThrow(() -> policy.validate(true));
    }

    @Test
    void shouldRejectUnavailableTitleAndLevelCombination() {
        assertThrows(IllegalStateException.class, () -> policy.validate(false));
    }
}
