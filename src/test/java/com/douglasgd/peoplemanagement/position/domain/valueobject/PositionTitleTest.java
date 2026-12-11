package com.douglasgd.peoplemanagement.position.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PositionTitleTest {

    @Test
    void shouldStripOuterWhitespaceAndPreserveLetterCase() {
        assertEquals("Software Engineer", new PositionTitle("  Software Engineer  ").value());
    }

    @Test
    void shouldRejectNullAndBlankTitles() {
        assertThrows(IllegalArgumentException.class, () -> new PositionTitle(null));
        assertThrows(IllegalArgumentException.class, () -> new PositionTitle(" \t "));
    }

    @Test
    void shouldEnforceMaximumTitleLength() {
        assertEquals(100, new PositionTitle("a".repeat(100)).value().length());
        assertThrows(IllegalArgumentException.class, () -> new PositionTitle("a".repeat(101)));
    }
}
