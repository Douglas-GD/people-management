package com.douglasgd.peoplemanagement.messaging.infrastructure;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class OutboxPropertiesTest {

    @Test
    void shouldRejectInvalidRetryConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxProperties(0, Duration.ofSeconds(1), Duration.ofSeconds(1), 2, Duration.ofMinutes(5)));
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxProperties(1, Duration.ofSeconds(1), Duration.ofSeconds(2), 2, Duration.ofSeconds(1)));
    }

    @Test
    void shouldAcceptApprovedRetryConfiguration() {
        assertDoesNotThrow(() -> new OutboxProperties(50, Duration.ofSeconds(60), Duration.ofSeconds(1), 2,
                Duration.ofMinutes(5)));
    }
}
