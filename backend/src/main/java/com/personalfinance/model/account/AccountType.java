package com.personalfinance.model.account;

import java.util.Arrays;

/** The supported kinds of financial accounts. */
public enum AccountType {
    BANK("BANK"),
    CREDIT_CARD("CREDIT_CARD"),
    CASH("CASH"),
    INVESTMENT("INVESTMENT"),
    LIABILITY("LIABILITY");

    private final String value;

    AccountType(String value) {
        this.value = value;
    }

    /** Returns the stable value stored in the database. */
    public String getValue() {
        return value;
    }

    /** Converts a stored database value into an account type. */
    public static AccountType fromValue(String value) {
        return Arrays.stream(values()).filter(type -> type.value.equals(value)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported account type: " + value));
    }
}
