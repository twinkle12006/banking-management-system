package com.banking.service;

import com.banking.exception.*;
import com.banking.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface for all money-movement operations.
 *
 * <p>All three operations use JDBC manual transaction management
 * (setAutoCommit / commit / rollback) to guarantee atomicity.
 */
public interface TransactionService {

    /**
     * Deposit money into an account.
     *
     * @return the recorded {@link Transaction}
     */
    Transaction deposit(String accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException;

    /**
     * Withdraw money from an account.
     *
     * @throws InsufficientFundsException if the balance would go negative
     */
    Transaction withdraw(String accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException;

    /**
     * Atomically transfer money from one account to another.
     * Both the debit and the credit happen in a single JDBC transaction.
     *
     * @throws InsufficientFundsException if the source balance is too low
     */
    void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException, BankingException;

    List<Transaction> getTransactionHistory(String accountNumber)
            throws AccountNotFoundException;
}
