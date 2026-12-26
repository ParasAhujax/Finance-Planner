package com.personalfinance.services.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalfinance.calculation.MonthlyProjectionCalculator;
import com.personalfinance.model.outbox.OutboxEvent;
import com.personalfinance.model.transaction.TransactionType;
import com.personalfinance.repository.OutboxEventRepository;
import com.personalfinance.services.transaction.TransactionService.TransactionCreatedEvent;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Polls durable events and performs the calculations they request. */
@Component
@Profile("!demo")
public class OutboxDispatcher {

    private static final Logger log = LoggerFactory.getLogger(OutboxDispatcher.class);
    private final OutboxEventRepository events;
    private final ObjectMapper json;
    private final MonthlyProjectionCalculator calculator;

    /** Injects event storage, JSON parsing, and the calculation service. */
    public OutboxDispatcher(OutboxEventRepository events, ObjectMapper json, MonthlyProjectionCalculator calculator) {
        this.events = events;
        this.json = json;
        this.calculator = calculator;
    }

    /** Processes up to fifty ready events on each scheduled polling cycle. */
    @Scheduled(fixedDelayString = "${finance.outbox.poll-interval-ms:1000}")
    @Transactional
    public void dispatchPending() {
        for (OutboxEvent event : events.lockPending(Instant.now(), 50)) {
            try {
                dispatch(event);
                event.markProcessed();
            } catch (Exception exception) {
                log.error("Outbox event processing failed eventId={} type={}",
                        event.getId(), event.getEventType(), exception);
                event.reschedule(exception.getMessage());
            }
        }
    }

    /** Routes a supported event to the calculation affected by it. */
    private void dispatch(OutboxEvent event) throws Exception {
        if (!"TransactionCreatedEvent".equals(event.getEventType())) {
            throw new IllegalArgumentException("Unsupported event type: " + event.getEventType());
        }

        TransactionCreatedEvent payload = json.readValue(event.getPayload(), TransactionCreatedEvent.class);
        calculator.recalculateActuals(payload.accountId(), payload.occurrenceDate(), event.getId());
        if (payload.type() == TransactionType.TRANSFER) {
            calculator.recalculateActuals(payload.counterpartyAccountId(), payload.occurrenceDate(), event.getId());
        }
    }
}
