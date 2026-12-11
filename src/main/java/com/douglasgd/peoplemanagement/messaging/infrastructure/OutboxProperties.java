package com.douglasgd.peoplemanagement.messaging.infrastructure;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("people-management.outbox")
public record OutboxProperties(
        int batchSize, Duration reservationTimeout, Duration retryInitialDelay, double retryMultiplier,
        Duration retryMaxDelay) {

    public OutboxProperties {
        if (batchSize < 1 || reservationTimeout.isNegative() || reservationTimeout.isZero()
                || retryInitialDelay.isNegative() || retryInitialDelay.isZero() || retryMultiplier < 1
                || retryMaxDelay.compareTo(retryInitialDelay) < 0) {
            throw new IllegalArgumentException("Outbox properties must be positive and consistent.");
        }
    }
}
