package com.douglasgd.peoplemanagement.employee.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EmployeeRegistrationPolicyTest {

    private final EmployeeRegistrationPolicy policy = new EmployeeRegistrationPolicy();

    @Test
    void shouldAcceptAvailableEmailAndExistingReferences() {
        assertDoesNotThrow(() -> policy.validate(true, true, true));
    }

    @Test
    void shouldRejectUnavailableEmailIndependently() {
        assertThrows(IllegalStateException.class, () -> policy.validate(false, true, true));
    }

    @Test
    void shouldRejectMissingDepartmentIndependently() {
        assertThrows(IllegalStateException.class, () -> policy.validate(true, false, true));
    }

    @Test
    void shouldRejectMissingPositionIndependently() {
        assertThrows(IllegalStateException.class, () -> policy.validate(true, true, false));
    }
}
