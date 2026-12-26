package com.personalfinance.services.transaction;

import com.personalfinance.model.transaction.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Validated data required to create a financial transaction. */
public record CreateTransactionCommand(
        @NotNull TransactionType type,
        @NotNull UUID accountId,
        UUID counterpartyAccountId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate occurrenceDate,
        LocalDate settlementDate,
        @Size(max = 500) String description,
        UUID correlationId) {
}
