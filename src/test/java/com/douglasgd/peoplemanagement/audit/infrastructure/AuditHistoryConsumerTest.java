package com.douglasgd.peoplemanagement.audit.infrastructure;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.douglasgd.peoplemanagement.shared.infrastructure.messaging.ProcessedEventStore;
import java.time.Instant;
import java.sql.Timestamp;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

class AuditHistoryConsumerTest {

    @Test
    void shouldBindAuditHistoryTimestampsAsJdbcTimestamps() {
        CapturingJdbcTemplate jdbcTemplate = new CapturingJdbcTemplate();
        ProcessedEventStore processedEvents = new ProcessedEventStore(jdbcTemplate) {
            @Override
            public boolean markIfNew(String consumerGroup, java.util.UUID eventId, Instant now) {
                return true;
            }
        };
        AuditHistoryConsumer consumer = new AuditHistoryConsumer(JsonMapper.builder().build(), processedEvents,
                jdbcTemplate, new ImmediateTransactionTemplate());

        consumer.consume("""
                {"eventId":"00000000-0000-0000-0000-000000000101","eventType":"RecordChangedEvent",
                "eventVersion":1,"aggregateType":"Department","aggregateId":"00000000-0000-0000-0000-000000000102",
                "aggregateVersion":1,"occurredAt":"2026-12-11T00:00:00Z","correlationId":"00000000-0000-0000-0000-000000000103",
                "payload":{"entityType":"Department","operation":"INSERT","snapshot":{"name":"Synthetic","costCenterCode":"CC-001",
                "createdAt":"2026-12-11T00:00:00Z","updatedAt":"2026-12-11T00:00:00Z"}}}
                """);

        assertTrue(jdbcTemplate.arguments[7] instanceof Timestamp);
        assertTrue(jdbcTemplate.arguments[8] instanceof Timestamp);
        assertTrue(jdbcTemplate.arguments[9] instanceof Timestamp);
        assertTrue(jdbcTemplate.arguments[10] instanceof Timestamp);
        assertTrue(jdbcTemplate.arguments[11] instanceof Timestamp);
    }

    private static final class CapturingJdbcTemplate extends JdbcTemplate {
        private Object[] arguments;

        @Override
        public int update(String sql, Object... args) {
            arguments = args;
            return 1;
        }
    }

    private static final class ImmediateTransactionTemplate extends TransactionTemplate {
        @Override
        public <T> T execute(TransactionCallback<T> action) {
            return action.doInTransaction(new SimpleTransactionStatus());
        }
    }
}
