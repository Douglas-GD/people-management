package com.douglasgd.peoplemanagement.shared.infrastructure.outbox;

import java.util.UUID;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboxEventJpaRepository extends JpaRepository<OutboxEventJpaEntity, UUID> {

    @Query(value = """
            SELECT candidate.* FROM outbox_events candidate
            WHERE candidate.status IN ('PENDING', 'FAILED') AND candidate.next_attempt_at <= :now
              AND NOT EXISTS (
                SELECT 1 FROM outbox_events previous
                WHERE previous.topic = candidate.topic AND previous.aggregate_id = candidate.aggregate_id
                  AND previous.aggregate_version < candidate.aggregate_version AND previous.status <> 'PUBLISHED')
            ORDER BY candidate.next_attempt_at, candidate.created_at
            FOR UPDATE SKIP LOCKED LIMIT :limit
            """, nativeQuery = true)
    List<OutboxEventJpaEntity> lockEligible(@Param("now") Instant now, @Param("limit") int limit);

    @Modifying
    @Query("""
            update OutboxEventJpaEntity event set event.status = 'PUBLISHED', event.publishedAt = :now,
            event.processingToken = null, event.processingStartedAt = null, event.updatedAt = :now
            where event.id = :id and event.status = 'PROCESSING' and event.processingToken = :token
            """)
    int markPublished(@Param("id") UUID id, @Param("token") UUID token, @Param("now") Instant now);

    @Modifying
    @Query("""
            update OutboxEventJpaEntity event set event.status = 'FAILED', event.attempts = event.attempts + 1,
            event.nextAttemptAt = :nextAttemptAt, event.processingToken = null, event.processingStartedAt = null,
            event.updatedAt = :now where event.id = :id and event.status = 'PROCESSING' and event.processingToken = :token
            """)
    int markFailed(@Param("id") UUID id, @Param("token") UUID token, @Param("nextAttemptAt") Instant nextAttemptAt,
                   @Param("now") Instant now);

    @Modifying
    @Query("""
            update OutboxEventJpaEntity event set event.status = 'FAILED', event.attempts = event.attempts + 1,
            event.nextAttemptAt = :nextAttemptAt, event.processingToken = null, event.processingStartedAt = null,
            event.updatedAt = :now where event.status = 'PROCESSING' and event.processingStartedAt < :expiredBefore
            """)
    int recoverExpired(@Param("expiredBefore") Instant expiredBefore, @Param("nextAttemptAt") Instant nextAttemptAt,
                       @Param("now") Instant now);
}
