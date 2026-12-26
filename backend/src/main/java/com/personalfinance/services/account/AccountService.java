package com.personalfinance.services.account;

import com.personalfinance.exceptions.ResourceNotFoundException;
import com.personalfinance.model.account.Account;
import com.personalfinance.model.account.AccountType;
import com.personalfinance.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

/** Contains account-related business operations. */
@Service
@Profile("!demo")
public class AccountService {

    private final AccountRepository repository;

    /** Injects the account database access layer. */
    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    /** Creates and persists a new active financial account. */
    @Transactional
    public Account create(String name, AccountType type, String currency, BigDecimal openingBalance) {
        Account account = new Account(UUID.randomUUID(), name, type, currency, openingBalance);
        return repository.save(account);
    }

    /** Returns an account or fails with a client-readable not-found error. */
    @Transactional(readOnly = true)
    public Account required(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    /** Lists the active accounts that can be used in the finance workspace. */
    @Transactional(readOnly = true)
    public List<Account> listActive() {
        return repository.findByActiveTrueOrderByNameAsc();
    }
}
