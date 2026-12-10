package com.douglasgd.peoplemanagement.shared.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class AggregateIdTest {

    @Test
    void shouldPreserveUuidValuesForTypedIdentifiers() {
        UUID value = UUID.randomUUID();

        assertEquals(value, new EmployeeId(value).value());
        assertEquals(value, new DepartmentId(value).value());
        assertEquals(value, new PositionId(value).value());
    }

    @Test
    void shouldRejectNullTypedIdentifierValues() {
        assertThrows(IllegalArgumentException.class, () -> new EmployeeId(null));
        assertThrows(IllegalArgumentException.class, () -> new DepartmentId(null));
        assertThrows(IllegalArgumentException.class, () -> new PositionId(null));
    }
}
