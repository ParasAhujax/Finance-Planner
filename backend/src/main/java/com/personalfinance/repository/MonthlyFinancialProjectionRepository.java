package com.personalfinance.repository;

import com.personalfinance.model.projection.MonthlyFinancialProjection;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Database access for calculated monthly account totals. */
public interface MonthlyFinancialProjectionRepository extends JpaRepository<MonthlyFinancialProjection, UUID> {

    /** Finds the summary for one account and the first day of a month. */
    Optional<MonthlyFinancialProjection> findByAccountIdAndPeriodStart(UUID accountId, LocalDate periodStart);
}
