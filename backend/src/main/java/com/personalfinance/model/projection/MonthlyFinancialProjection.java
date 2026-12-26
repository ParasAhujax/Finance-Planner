package com.personalfinance.model.projection;

import com.personalfinance.model.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Cached actual income, expense, and transfer totals for one account and month. */
@Entity
@Table(name = "monthly_financial_projections")
public class MonthlyFinancialProjection extends AuditedEntity {

    @Id private UUID id;
    @Column(name = "account_id", nullable = false) private UUID accountId;
    @Column(name = "period_start", nullable = false) private LocalDate periodStart;
    @Column(name = "actual_income", nullable = false, precision = 19, scale = 2)
    private BigDecimal actualIncome = BigDecimal.ZERO;

    @Column(name = "actual_expense", nullable = false, precision = 19, scale = 2)
    private BigDecimal actualExpense = BigDecimal.ZERO;

    @Column(name = "actual_transfers", nullable = false, precision = 19, scale = 2)
    private BigDecimal actualTransfers = BigDecimal.ZERO;
    @Column(name = "calculation_version", nullable = false) private String calculationVersion;
    @Column(name = "source_event_id") private UUID sourceEventId;
    @Column(name = "calculated_at", nullable = false) private Instant calculatedAt;
    @Version private long version;

    /** Required by JPA when restoring a monthly total from the database. */
    protected MonthlyFinancialProjection() {
    }

    /** Creates the empty monthly summary before totals are calculated. */
    public MonthlyFinancialProjection(UUID accountId, LocalDate periodStart, String calculationVersion) {
        this.id = UUID.randomUUID();
        this.accountId = accountId;
        this.periodStart = periodStart;
        this.calculationVersion = calculationVersion;
    }

    /** Replaces every actual total with freshly calculated values. */
    public void replaceActuals(BigDecimal income, BigDecimal expense, BigDecimal transfers, UUID eventId) {
        actualIncome = income;
        actualExpense = expense;
        actualTransfers = transfers;
        sourceEventId = eventId;
        calculatedAt = Instant.now();
    }

    public UUID getAccountId() { return accountId; }
    public LocalDate getPeriodStart() { return periodStart; }
    public BigDecimal getActualIncome() { return actualIncome; }
    public BigDecimal getActualExpense() { return actualExpense; }
    public BigDecimal getActualTransfers() { return actualTransfers; }
    public String getCalculationVersion() { return calculationVersion; }
}
