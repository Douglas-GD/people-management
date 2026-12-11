package com.douglasgd.peoplemanagement.shared.infrastructure.messaging;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class ProcessedEventStoreTest {

    @Test
    void shouldBindProcessingTimestampsAsJdbcTimestamps() {
        CapturingJdbcTemplate jdbcTemplate = new CapturingJdbcTemplate();
        ProcessedEventStore store = new ProcessedEventStore(jdbcTemplate);

        assertTrue(store.markIfNew("consumer", UUID.randomUUID(), Instant.parse("2026-12-11T00:00:00Z")));

        assertTrue(jdbcTemplate.arguments[3] instanceof Timestamp);
        assertTrue(jdbcTemplate.arguments[4] instanceof Timestamp);
    }

    private static final class CapturingJdbcTemplate extends JdbcTemplate {
        private Object[] arguments;

        @Override
        public int update(String sql, Object... args) {
            arguments = args;
            return 1;
        }
    }
}
