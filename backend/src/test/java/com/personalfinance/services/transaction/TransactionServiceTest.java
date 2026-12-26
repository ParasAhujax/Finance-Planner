package com.personalfinance.services.transaction;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalfinance.model.transaction.FinancialTransaction;
import com.personalfinance.model.transaction.TransactionType;
import com.personalfinance.repository.FinancialTransactionRepository;
import com.personalfinance.repository.OutboxEventRepository;
import com.personalfinance.services.account.AccountService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Verifies transaction creation and its durable outbox-event side effect. */
class TransactionServiceTest {

    private final FinancialTransactionRepository transactions = mock(FinancialTransactionRepository.class);
    private final OutboxEventRepository outbox = mock(OutboxEventRepository.class);
    private final AccountService accounts = mock(AccountService.class);
    private final TransactionService service = new TransactionService(
            transactions, outbox, accounts, new ObjectMapper());

    @Test
    void persistsExpenseAndDurableEventInTheApplicationTransaction() {
        UUID account = UUID.randomUUID();
        when(transactions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(outbox.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        FinancialTransaction created = service.create(new CreateTransactionCommand(
                TransactionType.EXPENSE, account, null, new BigDecimal("8000.00"),
                LocalDate.of(2026, 9, 18), LocalDate.of(2026, 10, 5),
                "Card purchase", UUID.randomUUID()));

        assertEquals(TransactionType.EXPENSE, created.getType());
        verify(accounts).required(account);
        verify(transactions).save(any(FinancialTransaction.class));
        verify(outbox).save(argThat(event -> event.getEventType().equals("TransactionCreatedEvent")
                && event.getAggregateId().equals(created.getId())));
    }

    @Test
    void rejectsNonTransferWithCounterparty() {
        CreateTransactionCommand command = new CreateTransactionCommand(
                TransactionType.EXPENSE, UUID.randomUUID(), UUID.randomUUID(), BigDecimal.ONE,
                LocalDate.now(), null, "invalid", null);

        assertThrows(IllegalArgumentException.class, () -> service.create(command));
        verifyNoInteractions(transactions, outbox);
    }
}
