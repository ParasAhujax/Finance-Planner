package com.personalfinance.repository;

import com.personalfinance.model.outbox.OutboxEvent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Database access for events waiting for background processing. */
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    /** Locks a batch of ready events without blocking another dispatcher instance. */
    @Query(value = "select * from outbox_events where status = 'PENDING' and available_at <= :now "
            + "order by occurred_at for update skip locked limit :limit", nativeQuery = true)
    List<OutboxEvent> lockPending(@Param("now") Instant now, @Param("limit") int limit);
}
