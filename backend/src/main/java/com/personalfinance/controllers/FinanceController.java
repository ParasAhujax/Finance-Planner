package com.personalfinance.controllers;

import com.personalfinance.model.account.Account;
import com.personalfinance.model.account.AccountType;
import com.personalfinance.model.transaction.FinancialTransaction;
import com.personalfinance.model.transaction.TransactionType;
import com.personalfinance.services.account.AccountService;
import com.personalfinance.services.transaction.CreateTransactionCommand;
import com.personalfinance.services.transaction.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** HTTP endpoints for creating accounts and financial transactions. */
@RestController
@RequestMapping("/api/v1")
@Profile("!demo")
public class FinanceController {

    private final AccountService accounts;
    private final TransactionService transactions;

    /** Injects the services used by the API endpoints. */
    public FinanceController(AccountService accounts, TransactionService transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    /** Creates an account and returns its API representation. */
    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request) {
        Account account = accounts.create(
                request.name(), request.type(), request.currency(), request.openingBalance());
        return AccountResponse.from(account);
    }

    /** Lists active accounts for the dashboard and transaction form. */
    @GetMapping("/accounts")
    public List<AccountResponse> listAccounts() {
        return accounts.listActive().stream().map(AccountResponse::from).toList();
    }

    /** Creates a transaction and queues its monthly-total recalculation. */
    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        FinancialTransaction transaction = transactions.create(new CreateTransactionCommand(
                request.type(), request.accountId(), request.counterpartyAccountId(), request.amount(),
                request.occurrenceDate(), request.settlementDate(), request.description(), request.correlationId()));
        return TransactionResponse.from(transaction);
    }

    /** Lists the newest transactions for the dashboard activity feed. */
    @GetMapping("/transactions")
    public List<TransactionResponse> listTransactions() {
        return transactions.listRecent().stream().map(TransactionResponse::from).toList();
    }

    /** Request body for the account-creation endpoint. */
    public record CreateAccountRequest(
            @NotBlank @Size(max = 120) String name,
            @NotNull AccountType type,
            @Pattern(regexp = "[A-Z]{3}") String currency,
            @NotNull @DecimalMin("0.00") BigDecimal openingBalance) {
    }

    /** Account fields returned after a successful account request. */
    public record AccountResponse(UUID id, String name, AccountType type, String currency, BigDecimal openingBalance) {
        /** Converts the persistence model into an API response. */
        static AccountResponse from(Account account) {
            return new AccountResponse(account.getId(), account.getName(), account.getType(),
                    account.getCurrency(), account.getOpeningBalance());
        }
    }

    /** Request body for the transaction-creation endpoint. */
    public record CreateTransactionRequest(
            @NotNull TransactionType type,
            @NotNull UUID accountId,
            UUID counterpartyAccountId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotNull LocalDate occurrenceDate,
            LocalDate settlementDate,
            @Size(max = 500) String description,
            UUID correlationId) {
    }

    /** Transaction fields returned after a successful transaction request. */
    public record TransactionResponse(UUID id, TransactionType type, UUID accountId, UUID counterpartyAccountId,
                                      BigDecimal amount, LocalDate occurrenceDate, LocalDate settlementDate,
                                      String description) {
        /** Converts the persistence model into an API response. */
        static TransactionResponse from(FinancialTransaction transaction) {
            return new TransactionResponse(transaction.getId(), transaction.getType(), transaction.getAccountId(),
                    transaction.getCounterpartyAccountId(), transaction.getAmount(), transaction.getOccurrenceDate(),
                    transaction.getSettlementDate(), transaction.getDescription());
        }
    }
}
