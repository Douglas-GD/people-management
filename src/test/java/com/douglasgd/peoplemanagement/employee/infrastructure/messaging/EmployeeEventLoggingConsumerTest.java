package com.douglasgd.peoplemanagement.employee.infrastructure.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.ProcessedEventStore;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

class EmployeeEventLoggingConsumerTest {

    @Test
    void shouldLogStructuredMetadataWithoutEmployeePersonalData() {
        UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000101");
        UUID correlationId = UUID.fromString("00000000-0000-0000-0000-000000000102");
        Logger logger = (Logger) LoggerFactory.getLogger(EmployeeEventLoggingConsumer.class);
        ListAppender<ILoggingEvent> events = new ListAppender<>();
        events.start();
        logger.addAppender(events);
        try {
            EmployeeEventLoggingConsumer consumer = new EmployeeEventLoggingConsumer(JsonMapper.builder().build(),
                    new NewEventStore(), new ImmediateTransactionTemplate());

            consumer.consume("""
                    {"eventId":"00000000-0000-0000-0000-000000000101","eventType":"EmployeeCreatedEvent",
                    "eventVersion":1,"aggregateType":"Employee","aggregateId":"00000000-0000-0000-0000-000000000103",
                    "aggregateVersion":1,"occurredAt":"2026-12-11T00:00:00Z","correlationId":"00000000-0000-0000-0000-000000000102",
                    "payload":{"name":"Sensitive Synthetic Name","email":"sensitive@example.test"}}
                    """);

            assertEquals(1, events.list.size());
            String message = events.list.getFirst().getFormattedMessage();
            assertTrue(message.contains("eventId=" + eventId));
            assertTrue(message.contains("correlationId=" + correlationId));
            assertTrue(message.contains("eventType=EmployeeCreatedEvent"));
            assertFalse(message.contains("Sensitive Synthetic Name"));
            assertFalse(message.contains("sensitive@example.test"));
        } finally {
            logger.detachAppender(events);
            events.stop();
        }
    }

    private static final class NewEventStore extends ProcessedEventStore {

        private NewEventStore() {
            super(new JdbcTemplate());
        }

        @Override
        public boolean markIfNew(String consumerGroup, UUID eventId, Instant now) {
            return true;
        }
    }

    private static final class ImmediateTransactionTemplate extends TransactionTemplate {

        @Override
        public <T> T execute(TransactionCallback<T> action) {
            return action.doInTransaction(new SimpleTransactionStatus());
        }
    }
}
