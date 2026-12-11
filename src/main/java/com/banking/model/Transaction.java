package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a single ledger entry.
 *
 * <p>Every deposit, withdrawal, and each leg of a transfer
 * produces one Transaction row.
 */
public class Transaction {

    private int transactionId;
    private int accountId;
    private String accountNumber;        // denormalized for display convenience
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private String relatedAccountNumber; // set for transfers
    private LocalDateTime transactionDate;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public Transaction() {}

    /** Constructor used before the transaction has a DB-generated id. */
    public Transaction(int accountId, TransactionType type,
                       BigDecimal amount, BigDecimal balanceAfter,
                       String description, String relatedAccountNumber) {
        this.accountId             = accountId;
        this.type                  = type;
        this.amount                = amount;
        this.balanceAfter          = balanceAfter;
        this.description           = description;
        this.relatedAccountNumber  = relatedAccountNumber;
    }

    /** Full constructor — used when loading from the database. */
    public Transaction(int transactionId, int accountId, String accountNumber,
                       TransactionType type, BigDecimal amount,
                       BigDecimal balanceAfter, String description,
                       String relatedAccountNumber, LocalDateTime transactionDate) {
        this.transactionId         = transactionId;
        this.accountId             = accountId;
        this.accountNumber         = accountNumber;
        this.type                  = type;
        this.amount                = amount;
        this.balanceAfter          = balanceAfter;
        this.description           = description;
        this.relatedAccountNumber  = relatedAccountNumber;
        this.transactionDate       = transactionDate;
    }

    // ----------------------------------------------------------------
    // Getters and setters
    // ----------------------------------------------------------------

    public int getTransactionId()                   { return transactionId; }
    public void setTransactionId(int v)             { this.transactionId = v; }

    public int getAccountId()                       { return accountId; }
    public void setAccountId(int v)                 { this.accountId = v; }

    public String getAccountNumber()                { return accountNumber; }
    public void setAccountNumber(String v)          { this.accountNumber = v; }

    public TransactionType getType()                { return type; }
    public void setType(TransactionType v)          { this.type = v; }

    public BigDecimal getAmount()                   { return amount; }
    public void setAmount(BigDecimal v)             { this.amount = v; }

    public BigDecimal getBalanceAfter()             { return balanceAfter; }
    public void setBalanceAfter(BigDecimal v)       { this.balanceAfter = v; }

    public String getDescription()                  { return description; }
    public void setDescription(String v)            { this.description = v; }

    public String getRelatedAccountNumber()         { return relatedAccountNumber; }
    public void setRelatedAccountNumber(String v)   { this.relatedAccountNumber = v; }

    public LocalDateTime getTransactionDate()       { return transactionDate; }
    public void setTransactionDate(LocalDateTime v) { this.transactionDate = v; }

    @Override
    public String toString() {
        return String.format(
                "Transaction{id=%d, account='%s', type=%s, amount=%.2f, balanceAfter=%.2f, date=%s}",
                transactionId, accountNumber, type, amount, balanceAfter, transactionDate);
    }
}
