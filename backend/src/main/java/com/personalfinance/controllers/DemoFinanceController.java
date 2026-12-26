package com.personalfinance.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalfinance.model.account.AccountType;
import com.personalfinance.model.transaction.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** File-backed API for the default demo profile. New entries last until restart. */
@RestController
@RequestMapping("/api/v1")
@Profile("demo")
public class DemoFinanceController {
    private final List<AccountResponse> accounts;
    private final List<TransactionResponse> transactions;

    /** Loads version-controlled sample records without requiring PostgreSQL. */
    public DemoFinanceController(ObjectMapper objectMapper) {
        try (var input = new ClassPathResource("demo/finance-data.json").getInputStream()) {
            DemoData data = objectMapper.readValue(input, DemoData.class);
            accounts = new ArrayList<>(data.accounts());
            transactions = new ArrayList<>(data.transactions());
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load demo finance data", exception);
        }
    }

    @GetMapping("/accounts")
    public List<AccountResponse> listAccounts() {
        return accounts.stream().sorted(Comparator.comparing(AccountResponse::name)).toList();
    }

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse account = new AccountResponse(UUID.randomUUID(), request.name(), request.type(),
                request.currency(), request.openingBalance());
        accounts.add(account);
        return account;
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> listTransactions() {
        return transactions.stream().sorted(Comparator.comparing(TransactionResponse::occurrenceDate).reversed())
                .limit(50).toList();
    }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        requireAccount(request.accountId());
        boolean transfer = request.type() == TransactionType.TRANSFER;
        if (transfer != (request.counterpartyAccountId() != null)) {
            throw new IllegalArgumentException("Transfers require a destination account; other entries must not have one");
        }
        if (transfer) {
            requireAccount(request.counterpartyAccountId());
            if (request.accountId().equals(request.counterpartyAccountId())) {
                throw new IllegalArgumentException("Transfer accounts must differ");
            }
        }
        TransactionResponse transaction = new TransactionResponse(UUID.randomUUID(), request.type(), request.accountId(),
                request.counterpartyAccountId(), request.amount(), request.occurrenceDate(), request.settlementDate(),
                request.description());
        transactions.add(transaction);
        return transaction;
    }

    private void requireAccount(UUID id) {
        if (accounts.stream().noneMatch(account -> account.id().equals(id))) {
            throw new IllegalArgumentException("Account not found: " + id);
        }
    }

    record DemoData(List<AccountResponse> accounts, List<TransactionResponse> transactions) { }
    record CreateAccountRequest(@NotBlank @Size(max = 120) String name, @NotNull AccountType type,
                                @Pattern(regexp = "[A-Z]{3}") String currency,
                                @NotNull @DecimalMin("0.00") BigDecimal openingBalance) { }
    record AccountResponse(UUID id, String name, AccountType type, String currency, BigDecimal openingBalance) { }
    record CreateTransactionRequest(@NotNull TransactionType type, @NotNull UUID accountId, UUID counterpartyAccountId,
                                    @NotNull @DecimalMin("0.01") BigDecimal amount, @NotNull LocalDate occurrenceDate,
                                    LocalDate settlementDate, @Size(max = 500) String description) { }
    record TransactionResponse(UUID id, TransactionType type, UUID accountId, UUID counterpartyAccountId,
                               BigDecimal amount, LocalDate occurrenceDate, LocalDate settlementDate,
                               String description) { }
}
