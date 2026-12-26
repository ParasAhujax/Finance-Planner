package com.personalfinance.repository;

import com.personalfinance.model.transaction.FinancialTransaction;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Database access and reporting queries for financial transactions. */
public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, UUID> {

    /** Lists newest transactions first for the activity feed. */
    List<FinancialTransaction> findTop50ByOrderByOccurrenceDateDesc();

    /** Finds all transactions affecting an account during one calendar month. */
    @Query("select t from FinancialTransaction t where t.accountId = :accountId "
            + "and t.occurrenceDate >= :start and t.occurrenceDate < :end")
    List<FinancialTransaction> findForAccountAndPeriod(
            @Param("accountId") UUID accountId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);
}
