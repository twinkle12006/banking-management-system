package com.banking.dao;

import com.banking.model.Transaction;

import java.sql.Connection;
import java.util.List;

/**
 * Data-Access interface for {@link Transaction} entities.
 */
public interface TransactionDao {

    /**
     * Insert a transaction row within an existing database transaction.
     *
     * @param conn        the connection whose transaction this insert joins
     * @param transaction the transaction to record
     * @return the auto-generated transaction id
     */
    int save(Connection conn, Transaction transaction);

    /** Return all transactions for one account, newest first. */
    List<Transaction> findByAccountId(int accountId);

    /** Return all transactions for one account number, newest first. */
    List<Transaction> findByAccountNumber(String accountNumber);

    /** Return the last {@code limit} transactions across all accounts. */
    List<Transaction> findRecent(int limit);
}
