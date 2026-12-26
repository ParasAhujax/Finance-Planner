package com.personalfinance.model.transaction;

import com.personalfinance.model.AuditedEntity;
import com.personalfinance.utils.converter.TransactionTypeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** An immutable financial movement recorded against one or two accounts. */
@Entity
@Table(name = "financial_transactions")
public class FinancialTransaction extends AuditedEntity {

    @Id private UUID id;
    @Convert(converter = TransactionTypeConverter.class)
    @Column(name = "transaction_type", nullable = false) private TransactionType type;
    @Column(name = "account_id", nullable = false) private UUID accountId;
    @Column(name = "counterparty_account_id") private UUID counterpartyAccountId;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(name = "occurrence_date", nullable = false) private LocalDate occurrenceDate;
    @Column(name = "settlement_date") private LocalDate settlementDate;
    @Column(length = 500) private String description;
    @Column(name = "correlation_id", nullable = false) private UUID correlationId;
    @Version private long version;

    /** Required by JPA when restoring a transaction from the database. */
    protected FinancialTransaction() {
    }

    /** Creates a transaction from validated input. */
    public FinancialTransaction(UUID id, TransactionType type, UUID accountId, UUID counterpartyAccountId,
                                BigDecimal amount, LocalDate occurrenceDate, LocalDate settlementDate,
                                String description, UUID correlationId) {
        this.id = id;
        this.type = type;
        this.accountId = accountId;
        this.counterpartyAccountId = counterpartyAccountId;
        this.amount = amount;
        this.occurrenceDate = occurrenceDate;
        this.settlementDate = settlementDate;
        this.description = description;
        this.correlationId = correlationId;
    }

    public UUID getId() { return id; }
    public TransactionType getType() { return type; }
    public UUID getAccountId() { return accountId; }
    public UUID getCounterpartyAccountId() { return counterpartyAccountId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getOccurrenceDate() { return occurrenceDate; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public String getDescription() { return description; }
    public UUID getCorrelationId() { return correlationId; }
    public long getVersion() { return version; }
}
