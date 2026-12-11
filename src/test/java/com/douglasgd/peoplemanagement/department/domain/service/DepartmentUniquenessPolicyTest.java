package com.douglasgd.peoplemanagement.department.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DepartmentUniquenessPolicyTest {

    private final DepartmentUniquenessPolicy policy = new DepartmentUniquenessPolicy();

    @Test
    void shouldAcceptAvailableNameAndCostCenterCode() {
        assertDoesNotThrow(() -> policy.validate(true, true));
    }

    @Test
    void shouldRejectUnavailableNameIndependently() {
        assertThrows(IllegalStateException.class, () -> policy.validate(false, true));
    }

    @Test
    void shouldRejectUnavailableCostCenterCodeIndependently() {
        assertThrows(IllegalStateException.class, () -> policy.validate(true, false));
    }
}
