package com.personalfinance.model.account;

import com.personalfinance.model.AuditedEntity;
import com.personalfinance.utils.converter.AccountTypeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.UUID;

/** A bank, cash, credit-card, investment, or liability account owned by the user. */
@Entity
@Table(name = "accounts")
public class Account extends AuditedEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Convert(converter = AccountTypeConverter.class)
    @Column(name = "account_type", nullable = false)
    private AccountType type;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "opening_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal openingBalance;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    private long version;

    /** Required by JPA when restoring an account from the database. */
    protected Account() {
    }

    /** Creates an active account with its starting balance. */
    public Account(UUID id, String name, AccountType type, String currency, BigDecimal openingBalance) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.openingBalance = openingBalance;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public AccountType getType() { return type; }
    public String getCurrency() { return currency; }
    public BigDecimal getOpeningBalance() { return openingBalance; }
    public boolean isActive() { return active; }
    public long getVersion() { return version; }
}
