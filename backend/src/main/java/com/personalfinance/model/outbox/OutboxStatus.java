package com.personalfinance.model.outbox;

import java.util.Arrays;

/** Processing states for a queued background event. */
public enum OutboxStatus {
    PENDING("PENDING"), PROCESSING("PROCESSING"), PROCESSED("PROCESSED"), FAILED("FAILED");
    private final String value;
    OutboxStatus(String value) { this.value = value; }
    /** Returns the stable value stored in the database. */
    public String getValue() { return value; }
    /** Converts a stored database value into an outbox status. */
    public static OutboxStatus fromValue(String value) {
        return Arrays.stream(values()).filter(status -> status.value.equals(value)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported outbox status: " + value));
    }
}
