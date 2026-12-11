package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a bank account owned by a {@link Customer}.
 *
 * <p>BigDecimal is used for monetary values to avoid the rounding
 * errors that occur with floating-point types (double / float).
 */
public class Account {

    private int accountId;
    private String accountNumber;   // e.g. "ACC0000001"
    private int customerId;
    private AccountType accountType;
    private BigDecimal balance;
    private boolean active;
    private LocalDateTime createdAt;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public Account() {}

    /** Used when opening a new account before it has a DB-generated id. */
    public Account(String accountNumber, int customerId,
                   AccountType accountType, BigDecimal initialBalance) {
        this.accountNumber = accountNumber;
        this.customerId    = customerId;
        this.accountType   = accountType;
        this.balance       = initialBalance;
        this.active        = true;
    }

    /** Full constructor — used when loading from the database. */
    public Account(int accountId, String accountNumber, int customerId,
                   AccountType accountType, BigDecimal balance,
                   boolean active, LocalDateTime createdAt) {
        this.accountId     = accountId;
        this.accountNumber = accountNumber;
        this.customerId    = customerId;
        this.accountType   = accountType;
        this.balance       = balance;
        this.active        = active;
        this.createdAt     = createdAt;
    }

    // ----------------------------------------------------------------
    // Getters and setters
    // ----------------------------------------------------------------

    public int getAccountId()                   { return accountId; }
    public void setAccountId(int v)             { this.accountId = v; }

    public String getAccountNumber()            { return accountNumber; }
    public void setAccountNumber(String v)      { this.accountNumber = v; }

    public int getCustomerId()                  { return customerId; }
    public void setCustomerId(int v)            { this.customerId = v; }

    public AccountType getAccountType()         { return accountType; }
    public void setAccountType(AccountType v)   { this.accountType = v; }

    public BigDecimal getBalance()              { return balance; }
    public void setBalance(BigDecimal v)        { this.balance = v; }

    public boolean isActive()                   { return active; }
    public void setActive(boolean v)            { this.active = v; }

    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime v)   { this.createdAt = v; }

    @Override
    public String toString() {
        return String.format(
                "Account{number='%s', type=%s, balance=%.2f, active=%b}",
                accountNumber, accountType, balance, active);
    }
}
