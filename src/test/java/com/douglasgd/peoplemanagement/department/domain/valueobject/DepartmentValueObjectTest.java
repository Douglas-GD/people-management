package com.douglasgd.peoplemanagement.department.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DepartmentValueObjectTest {

    @Test
    void shouldStripOuterWhitespaceAndPreserveLetterCase() {
        assertEquals("People & Culture", new DepartmentName("  People & Culture  ").value());
        assertEquals("CC-001", new CostCenterCode("  CC-001  ").value());
    }

    @Test
    void shouldRejectNullAndBlankValues() {
        assertThrows(IllegalArgumentException.class, () -> new DepartmentName(null));
        assertThrows(IllegalArgumentException.class, () -> new DepartmentName(" \t "));
        assertThrows(IllegalArgumentException.class, () -> new CostCenterCode(null));
        assertThrows(IllegalArgumentException.class, () -> new CostCenterCode(" \t "));
    }

    @Test
    void shouldEnforceDepartmentValueObjectLimitsIndependently() {
        assertEquals(100, new DepartmentName("a".repeat(100)).value().length());
        assertThrows(IllegalArgumentException.class, () -> new DepartmentName("a".repeat(101)));
        assertEquals(50, new CostCenterCode("a".repeat(50)).value().length());
        assertThrows(IllegalArgumentException.class, () -> new CostCenterCode("a".repeat(51)));
    }
}
