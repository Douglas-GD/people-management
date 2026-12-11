package com.douglasgd.peoplemanagement.messaging.infrastructure;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import com.douglasgd.peoplemanagement.shared.infrastructure.outbox.OutboxEventJpaEntity;
import com.douglasgd.peoplemanagement.shared.infrastructure.outbox.OutboxEventJpaRepository;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/** Publishes committed Outbox rows without holding a database transaction while waiting for Kafka. */
@Component
@ConditionalOnProperty(prefix = "people-management.messaging", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TransactionalOutboxPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionalOutboxPublisher.class);
    private final OutboxEventJpaRepository repository;
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed Kafka collaborator.")
    private final KafkaTemplate<String, String> kafkaTemplate;
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed transaction collaborator.")
    private final TransactionTemplate transactionTemplate;
    private final OutboxProperties properties;
    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed metrics collaborator.")
    private final MeterRegistry meterRegistry;

    public TransactionalOutboxPublisher(
            OutboxEventJpaRepository repository, KafkaTemplate<String, String> kafkaTemplate,
            TransactionTemplate transactionTemplate, OutboxProperties properties, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.transactionTemplate = transactionTemplate;
        this.properties = properties;
        this.meterRegistry = meterRegistry;
    }

    @Scheduled(fixedDelayString = "${people-management.outbox.poll-interval-ms:1000}")
    public void publishPendingEvents() {
        Instant now = Instant.now();
        recoverExpiredReservations(now);
        reserve(now).forEach(this::publish);
    }

    private List<Reservation> reserve(Instant now) {
        return transactionTemplate.execute(status -> repository.lockEligible(now, properties.batchSize()).stream()
                .map(event -> {
                    UUID token = UUID.randomUUID();
                    event.reserve(token, now);
                    return new Reservation(event.id(), token, event.topic(), event.messageKey(), event.payload(), event.attempts());
                }).toList());
    }

    private void publish(Reservation reservation) {
        try {
            kafkaTemplate.send(reservation.topic(), reservation.messageKey(), reservation.payload()).get();
            transactionTemplate.execute(status -> repository.markPublished(
                    reservation.id(), reservation.token(), Instant.now()));
            meterRegistry.counter("people_management.outbox.published").increment();
            LOGGER.info("outbox_event_published eventId={} correlation=unavailable", reservation.id());
        } catch (Exception exception) {
            Instant now = Instant.now();
            transactionTemplate.execute(status -> repository.markFailed(
                    reservation.id(), reservation.token(), nextAttempt(now, reservation.attempts()), now));
            meterRegistry.counter("people_management.outbox.failed").increment();
            LOGGER.warn("outbox_event_publish_failed eventId={} reason={}", reservation.id(),
                    exception.getClass().getSimpleName());
        }
    }

    private void recoverExpiredReservations(Instant now) {
        int recovered = transactionTemplate.execute(status -> repository.recoverExpired(
                now.minus(properties.reservationTimeout()), now.plus(properties.retryInitialDelay()), now));
        if (recovered > 0) {
            meterRegistry.counter("people_management.outbox.recovered").increment(recovered);
        }
    }

    private Instant nextAttempt(Instant now, int attempts) {
        double factor = Math.pow(properties.retryMultiplier(), attempts);
        long delay = Math.min(properties.retryMaxDelay().toMillis(),
                Math.round(properties.retryInitialDelay().toMillis() * factor));
        return now.plusMillis(delay);
    }

    private record Reservation(UUID id, UUID token, String topic, String messageKey, String payload, int attempts) {
    }
}
