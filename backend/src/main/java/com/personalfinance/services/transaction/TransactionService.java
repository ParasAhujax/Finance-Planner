package com.personalfinance.services.transaction;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalfinance.model.outbox.OutboxEvent;
import com.personalfinance.model.transaction.FinancialTransaction;
import com.personalfinance.model.transaction.TransactionType;
import com.personalfinance.repository.FinancialTransactionRepository;
import com.personalfinance.repository.OutboxEventRepository;
import com.personalfinance.services.account.AccountService;
import java.util.UUID;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

/** Creates transactions and queues the work needed to update monthly calculations. */
@Service
@Profile("!demo")
public class TransactionService {

    private final FinancialTransactionRepository transactions;
    private final OutboxEventRepository outbox;
    private final AccountService accounts;
    private final ObjectMapper json;

    /** Injects the collaborators required for transactional transaction creation. */
    public TransactionService(FinancialTransactionRepository transactions, OutboxEventRepository outbox,
                              AccountService accounts, ObjectMapper json) {
        this.transactions = transactions;
        this.outbox = outbox;
        this.accounts = accounts;
        this.json = json;
    }

    /** Saves a transaction and its durable outbox event as one database transaction. */
    @Transactional
    public FinancialTransaction create(CreateTransactionCommand command) {
        validate(command);
        accounts.required(command.accountId());
        if (command.counterpartyAccountId() != null) {
            accounts.required(command.counterpartyAccountId());
        }

        UUID correlationId = command.correlationId() == null ? UUID.randomUUID() : command.correlationId();
        FinancialTransaction transaction = new FinancialTransaction(
                UUID.randomUUID(), command.type(), command.accountId(), command.counterpartyAccountId(),
                command.amount(), command.occurrenceDate(), command.settlementDate(),
                command.description(), correlationId);

        transactions.save(transaction);
        outbox.save(new OutboxEvent(
                UUID.randomUUID(), "TransactionCreatedEvent", "FinancialTransaction", transaction.getId(),
                transaction.getVersion(), payload(transaction), correlationId, null));
        return transaction;
    }

    /** Returns the most recent transactions for the dashboard activity feed. */
    @Transactional(readOnly = true)
    public List<FinancialTransaction> listRecent() {
        return transactions.findTop50ByOrderByOccurrenceDateDesc();
    }

    /** Ensures transfers use a distinct counterparty and other entries do not have one. */
    private void validate(CreateTransactionCommand command) {
        boolean isTransfer = command.type() == TransactionType.TRANSFER;
        boolean hasCounterparty = command.counterpartyAccountId() != null;
        if (isTransfer != hasCounterparty) {
            throw new IllegalArgumentException(
                    "Transfers require a counterparty account; income and expenses must not have one");
        }
        if (isTransfer && command.accountId().equals(command.counterpartyAccountId())) {
            throw new IllegalArgumentException("Transfer accounts must differ");
        }
    }

    /** Serializes the small event payload consumed by the background dispatcher. */
    private String payload(FinancialTransaction transaction) {
        try {
            return json.writeValueAsString(new TransactionCreatedEvent(
                    transaction.getId(), transaction.getAccountId(), transaction.getCounterpartyAccountId(),
                    transaction.getType(), transaction.getAmount(), transaction.getOccurrenceDate(),
                    transaction.getSettlementDate()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot serialize outbox event", exception);
        }
    }

    /** The event data used to recalculate the affected monthly totals. */
    public record TransactionCreatedEvent(
            UUID transactionId,
            UUID accountId,
            UUID counterpartyAccountId,
            TransactionType type,
            java.math.BigDecimal amount,
            java.time.LocalDate occurrenceDate,
            java.time.LocalDate settlementDate) {
    }
}
