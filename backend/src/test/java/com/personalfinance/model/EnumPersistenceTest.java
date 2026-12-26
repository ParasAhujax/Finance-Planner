package com.personalfinance.model;

import com.personalfinance.model.account.AccountType;
import com.personalfinance.model.outbox.OutboxStatus;
import com.personalfinance.model.transaction.TransactionType;
import com.personalfinance.utils.converter.AccountTypeConverter;
import com.personalfinance.utils.converter.OutboxStatusConverter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies that enum values remain compatible with existing database rows. */
class EnumPersistenceTest {

    @Test
    void accountTypeUsesStableDatabaseValue() {
        AccountTypeConverter converter = new AccountTypeConverter();
        assertEquals("CREDIT_CARD", converter.convertToDatabaseColumn(AccountType.CREDIT_CARD));
        assertEquals(AccountType.CREDIT_CARD, converter.convertToEntityAttribute("CREDIT_CARD"));
        assertThrows(IllegalArgumentException.class, () -> AccountType.fromValue("CARD"));
    }

    @Test
    void transactionAndOutboxEnumsRoundTripDatabaseValues() {
        assertEquals(TransactionType.TRANSFER, TransactionType.fromValue("TRANSFER"));
        assertEquals("PENDING", new OutboxStatusConverter().convertToDatabaseColumn(OutboxStatus.PENDING));
        assertThrows(IllegalArgumentException.class, () -> OutboxStatus.fromValue("QUEUED"));
    }
}
