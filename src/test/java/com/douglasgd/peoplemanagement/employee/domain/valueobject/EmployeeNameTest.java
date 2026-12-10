package com.douglasgd.peoplemanagement.employee.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EmployeeNameTest {

    @Test
    void shouldStripOuterWhitespaceAndPreserveLetterCase() {
        assertEquals("Alice Smith", new EmployeeName("  Alice Smith  ").value());
    }

    @Test
    void shouldRejectNullAndBlankNames() {
        assertThrows(IllegalArgumentException.class, () -> new EmployeeName(null));
        assertThrows(IllegalArgumentException.class, () -> new EmployeeName(" \t "));
    }

    @Test
    void shouldEnforceMaximumNameLength() {
        assertEquals(150, new EmployeeName("a".repeat(150)).value().length());
        assertThrows(IllegalArgumentException.class, () -> new EmployeeName("a".repeat(151)));
    }
}
