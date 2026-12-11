package com.douglasgd.peoplemanagement.shared.infrastructure.messaging;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Uses the database uniqueness guarantee as the idempotency gate for every consumer group. */
@Repository
public class ProcessedEventStore {

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed JDBC collaborator.")
    private final JdbcTemplate jdbcTemplate;

    public ProcessedEventStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean markIfNew(String consumerGroup, UUID eventId, Instant now) {
        return jdbcTemplate.update("""
                INSERT INTO processed_events (id, consumer_group, event_id, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?) ON CONFLICT (consumer_group, event_id) DO NOTHING
                """, UUID.randomUUID(), consumerGroup, eventId, Timestamp.from(now), Timestamp.from(now)) == 1;
    }
}
