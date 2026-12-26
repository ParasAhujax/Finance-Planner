package com.personalfinance.model.transaction;

import java.util.Arrays;

/** The ways money can move through an account. */
public enum TransactionType {
    INCOME("INCOME"), EXPENSE("EXPENSE"), TRANSFER("TRANSFER");
    private final String value;
    TransactionType(String value) { this.value = value; }
    /** Returns the stable value stored in the database. */
    public String getValue() {
        return value;
    }

    /** Converts a stored database value into a transaction type. */
    public static TransactionType fromValue(String value) {
        return Arrays.stream(values())
                .filter(type -> type.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported transaction type: " + value));
    }
}
