package com.personalfinance.repository;

import com.personalfinance.model.account.Account;
import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Database access for user accounts. */
public interface AccountRepository extends JpaRepository<Account, UUID> {
    /** Lists active accounts in a stable, user-friendly order. */
    List<Account> findByActiveTrueOrderByNameAsc();
}
