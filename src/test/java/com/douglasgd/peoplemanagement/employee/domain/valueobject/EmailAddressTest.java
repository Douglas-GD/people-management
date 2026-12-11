package com.douglasgd.peoplemanagement.employee.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EmailAddressTest {

    @Test
    void shouldNormalizeEmailAddressAndCompareUsingTheNormalizedValue() {
        EmailAddress normalized = new EmailAddress("  ALICE@EXAMPLE.COM  ");

        assertEquals("alice@example.com", normalized.value());
        assertEquals(normalized, new EmailAddress("alice@example.com"));
        assertEquals(normalized.hashCode(), new EmailAddress("ALICE@EXAMPLE.COM").hashCode());
    }

    @Test
    void shouldRejectNullAndEmptyEmailAddresses() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAddress(null));
        assertThrows(IllegalArgumentException.class, () -> new EmailAddress("   "));
    }

    @Test
    void shouldRejectMalformedEmailAddresses() {
        String[] invalidAddresses = {
                "aliceexample.com",
                "alice@.com",
                "alice@example.",
                "alice@example..com",
                "alice@-example.com",
                "alice..smith@example.com",
                ".alice@example.com"
        };

        for (String invalidAddress : invalidAddresses) {
            assertThrows(IllegalArgumentException.class, () -> new EmailAddress(invalidAddress));
        }
    }

    @Test
    void shouldRejectAnEmailAddressWithMultipleAtCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAddress("alice@@example.com"));
    }

    @Test
    void shouldRejectAnEmailAddressWithInternalWhitespace() {
        assertThrows(IllegalArgumentException.class, () -> new EmailAddress("alice smith@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new EmailAddress("alice@exam ple.com"));
    }

    @Test
    void shouldAcceptAllowedCharactersInTheLocalPart() {
        assertDoesNotThrow(() -> new EmailAddress("alice.smith+hr_team@example.com"));
    }

    @Test
    void shouldAcceptALocalPartWithSixtyFourCharacters() {
        String email = "a".repeat(64) + "@example.com";

        assertDoesNotThrow(() -> new EmailAddress(email));
    }

    @Test
    void shouldRejectALocalPartWithSixtyFiveCharacters() {
        String email = "a".repeat(65) + "@example.com";

        assertThrows(IllegalArgumentException.class, () -> new EmailAddress(email));
    }

    @Test
    void shouldAcceptADomainLabelWithSixtyThreeCharacters() {
        String email = "alice@" + "a".repeat(63) + ".com";

        assertDoesNotThrow(() -> new EmailAddress(email));
    }

    @Test
    void shouldRejectADomainLabelWithSixtyFourCharacters() {
        String email = "alice@" + "a".repeat(64) + ".com";

        assertThrows(IllegalArgumentException.class, () -> new EmailAddress(email));
    }

    @Test
    void shouldAcceptAnEmailAddressWithExactlyTwoHundredAndFiftyFourCharacters() {
        String email = "a".repeat(64) + "@" + domainWithLabelLengths(63, 63, 61);

        assertEquals(254, email.length());
        assertDoesNotThrow(() -> new EmailAddress(email));
    }

    @Test
    void shouldRejectAnEmailAddressWithTwoHundredAndFiftyFiveCharacters() {
        String email = "a".repeat(64) + "@" + domainWithLabelLengths(63, 63, 62);

        assertEquals(255, email.length());

        assertThrows(IllegalArgumentException.class, () -> new EmailAddress(email));
    }

    private static String domainWithLabelLengths(int first, int second, int third) {
        return "a".repeat(first) + "." + "b".repeat(second) + "." + "c".repeat(third);
    }
}
