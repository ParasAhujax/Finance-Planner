package com.personalfinance.calculation;

import com.personalfinance.model.projection.MonthlyFinancialProjection;
import com.personalfinance.model.transaction.FinancialTransaction;
import com.personalfinance.model.transaction.TransactionType;
import com.personalfinance.repository.FinancialTransactionRepository;
import com.personalfinance.repository.MonthlyFinancialProjectionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Calculates and stores actual transaction totals for each account month. */
@Service
@Profile("!demo")
public class MonthlyProjectionCalculator {

    private final FinancialTransactionRepository transactions;
    private final MonthlyFinancialProjectionRepository projections;
    private final String calculationVersion;

    /** Injects transaction data, projection storage, and the current calculation version. */
    public MonthlyProjectionCalculator(FinancialTransactionRepository transactions,
                                       MonthlyFinancialProjectionRepository projections,
                                       @Value("${finance.projection.calculation-version}") String calculationVersion) {
        this.transactions = transactions;
        this.projections = projections;
        this.calculationVersion = calculationVersion;
    }

    /** Rebuilds actual totals for the month containing the supplied date. */
    @Transactional
    public void recalculateActuals(UUID accountId, LocalDate affectedDate, UUID sourceEventId) {
        LocalDate periodStart = affectedDate.withDayOfMonth(1);
        LocalDate periodEnd = periodStart.plusMonths(1);
        List<FinancialTransaction> entries = transactions.findForAccountAndPeriod(accountId, periodStart, periodEnd);

        MonthlyFinancialProjection projection = projections.findByAccountIdAndPeriodStart(accountId, periodStart)
                .orElseGet(() -> new MonthlyFinancialProjection(accountId, periodStart, calculationVersion));
        projection.replaceActuals(
                total(entries, TransactionType.INCOME),
                total(entries, TransactionType.EXPENSE),
                total(entries, TransactionType.TRANSFER),
                sourceEventId);
        projections.save(projection);
    }

    /** Adds the amounts of entries belonging to one transaction type. */
    private BigDecimal total(List<FinancialTransaction> entries, TransactionType type) {
        return entries.stream()
                .filter(entry -> entry.getType() == type)
                .map(FinancialTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
