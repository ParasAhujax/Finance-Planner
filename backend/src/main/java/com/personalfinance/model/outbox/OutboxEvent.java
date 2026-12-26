package com.personalfinance.model.outbox;

import com.personalfinance.model.AuditedEntity;
import com.personalfinance.utils.converter.OutboxStatusConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** A durable background event written with its business change. */
@Entity
@Table(name = "outbox_events")
public class OutboxEvent extends AuditedEntity {

    @Id private UUID id;
    @Column(name = "event_type", nullable = false) private String eventType;
    @Column(name = "aggregate_type", nullable = false) private String aggregateType;
    @Column(name = "aggregate_id", nullable = false) private UUID aggregateId;
    @Column(name = "aggregate_version", nullable = false) private long aggregateVersion;
    @Column(nullable = false, columnDefinition = "jsonb") private String payload;
    @Convert(converter = OutboxStatusConverter.class)
    @Column(nullable = false) private OutboxStatus status = OutboxStatus.PENDING;
    @Column(name = "retry_count", nullable = false) private int retryCount;
    @Column(name = "occurred_at", nullable = false) private Instant occurredAt;
    @Column(name = "available_at", nullable = false) private Instant availableAt;
    @Column(name = "processed_at") private Instant processedAt;
    @Column(name = "locked_at") private Instant lockedAt;
    @Column(name = "error_detail") private String errorDetail;
    @Column(name = "correlation_id", nullable = false) private UUID correlationId;
    @Column(name = "causation_id") private UUID causationId;

    /** Required by JPA when restoring an event from the database. */
    protected OutboxEvent() {
    }

    /** Creates an event ready for background processing. */
    public OutboxEvent(UUID id, String eventType, String aggregateType, UUID aggregateId,
                       long aggregateVersion, String payload, UUID correlationId, UUID causationId) {
        this.id = id;
        this.eventType = eventType;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.aggregateVersion = aggregateVersion;
        this.payload = payload;
        this.correlationId = correlationId;
        this.causationId = causationId;
        this.occurredAt = Instant.now();
        this.availableAt = occurredAt;
    }

    public UUID getId() { return id; }
    public String getEventType() { return eventType; }
    public UUID getAggregateId() { return aggregateId; }
    public String getPayload() { return payload; }
    public OutboxStatus getStatus() { return status; }
    public int getRetryCount() { return retryCount; }
    public UUID getCorrelationId() { return correlationId; }

    /** Marks this event complete so the dispatcher will not process it again. */
    public void markProcessed() {
        status = OutboxStatus.PROCESSED;
        processedAt = Instant.now();
        lockedAt = null;
    }

    /** Schedules a retry with an exponential back-off capped at five minutes. */
    public void reschedule(String detail) {
        status = OutboxStatus.PENDING;
        retryCount++;
        errorDetail = detail;
        lockedAt = null;
        availableAt = Instant.now().plusSeconds(Math.min(300, 1L << Math.min(retryCount, 8)));
    }
}
