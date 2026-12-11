package com.banking.service;

import com.banking.dao.AccountDao;
import com.banking.dao.TransactionDao;
import com.banking.database.ConnectionPool;
import com.banking.exception.*;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.util.InputValidator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business-logic implementation of {@link TransactionService}.
 *
 * <p>This class demonstrates JDBC manual transaction management:
 * <ul>
 *   <li>{@code conn.setAutoCommit(false)} — groups statements into one unit of work</li>
 *   <li>{@code conn.commit()} — makes all changes permanent</li>
 *   <li>{@code conn.rollback()} — undoes all changes on any failure</li>
 * </ul>
 *
 * <p>The transfer method also uses SELECT … FOR UPDATE (via a dedicated
 * query inside updateBalance) which signals to MySQL that those rows
 * are locked for the duration of the transaction, preventing
 * concurrent transfers from causing an inconsistent balance.
 */
public class TransactionServiceImpl implements TransactionService {

    private final AccountDao     accountDao;
    private final TransactionDao transactionDao;
    private final ConnectionPool pool;

    public TransactionServiceImpl(AccountDao accountDao,
                                   TransactionDao transactionDao,
                                   ConnectionPool pool) {
        this.accountDao     = accountDao;
        this.transactionDao = transactionDao;
        this.pool           = pool;
    }

    // ----------------------------------------------------------------
    // deposit
    // ----------------------------------------------------------------

    @Override
    public Transaction deposit(String accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException {

        InputValidator.validateAmount(amount);

        Connection conn = null;
        try {
            conn = pool.getConnection();
            conn.setAutoCommit(false);                      // Begin transaction

            // Lock the row for the duration of this transaction
            Account account = findAndLock(conn, accountNumber);

            BigDecimal newBalance = account.getBalance().add(amount);
            accountDao.updateBalance(conn, accountNumber, newBalance);

            Transaction txn = new Transaction(
                    account.getAccountId(),
                    TransactionType.DEPOSIT,
                    amount,
                    newBalance,
                    "Deposit",
                    null);
            transactionDao.save(conn, txn);

            conn.commit();                                  // Commit
            return txn;

        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Deposit failed: " + e.getMessage(), e);
        } finally {
            pool.releaseConnection(conn);                   // Returns conn to pool, resets autoCommit
        }
    }

    // ----------------------------------------------------------------
    // withdraw
    // ----------------------------------------------------------------

    @Override
    public Transaction withdraw(String accountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException {

        InputValidator.validateAmount(amount);

        Connection conn = null;
        try {
            conn = pool.getConnection();
            conn.setAutoCommit(false);

            Account account = findAndLock(conn, accountNumber);

            if (account.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException(account.getBalance(), amount);
            }

            BigDecimal newBalance = account.getBalance().subtract(amount);
            accountDao.updateBalance(conn, accountNumber, newBalance);

            Transaction txn = new Transaction(
                    account.getAccountId(),
                    TransactionType.WITHDRAWAL,
                    amount,
                    newBalance,
                    "Withdrawal",
                    null);
            transactionDao.save(conn, txn);

            conn.commit();
            return txn;

        } catch (InsufficientFundsException e) {
            rollback(conn);
            throw e;                                        // re-throw typed exception
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Withdrawal failed: " + e.getMessage(), e);
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ----------------------------------------------------------------
    // transfer
    // ----------------------------------------------------------------

    @Override
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount)
            throws AccountNotFoundException, InvalidAmountException,
                   InsufficientFundsException, BankingException {

        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new BankingException("Cannot transfer to the same account.");
        }
        InputValidator.validateAmount(amount);

        Connection conn = null;
        try {
            conn = pool.getConnection();
            conn.setAutoCommit(false);                      // Begin transaction

            // Lock both rows — consistent ordering prevents deadlock
            // (always lock lower account number first)
            Account from, to;
            if (fromAccountNumber.compareTo(toAccountNumber) < 0) {
                from = findAndLock(conn, fromAccountNumber);
                to   = findAndLock(conn, toAccountNumber);
            } else {
                to   = findAndLock(conn, toAccountNumber);
                from = findAndLock(conn, fromAccountNumber);
            }

            if (from.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException(from.getBalance(), amount);
            }

            BigDecimal newFromBalance = from.getBalance().subtract(amount);
            BigDecimal newToBalance   = to.getBalance().add(amount);

            accountDao.updateBalance(conn, fromAccountNumber, newFromBalance);
            accountDao.updateBalance(conn, toAccountNumber,   newToBalance);

            // Record the debit leg
            Transaction debit = new Transaction(
                    from.getAccountId(),
                    TransactionType.TRANSFER_OUT,
                    amount,
                    newFromBalance,
                    "Transfer to " + toAccountNumber,
                    toAccountNumber);
            transactionDao.save(conn, debit);

            // Record the credit leg
            Transaction credit = new Transaction(
                    to.getAccountId(),
                    TransactionType.TRANSFER_IN,
                    amount,
                    newToBalance,
                    "Transfer from " + fromAccountNumber,
                    fromAccountNumber);
            transactionDao.save(conn, credit);

            conn.commit();                                  // Both legs committed atomically

        } catch (InsufficientFundsException | AccountNotFoundException | BankingException e) {
            rollback(conn);
            throw e;
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Transfer failed: " + e.getMessage(), e);
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ----------------------------------------------------------------
    // getTransactionHistory
    // ----------------------------------------------------------------

    @Override
    public List<Transaction> getTransactionHistory(String accountNumber)
            throws AccountNotFoundException {

        // Confirm the account exists before querying (gives a clean exception)
        accountDao.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        return transactionDao.findByAccountNumber(accountNumber);
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    /**
     * Looks up an account with a row-level lock (SELECT … FOR UPDATE).
     * This prevents another concurrent transaction from changing the
     * balance between our read and our write.
     */
    private Account findAndLock(Connection conn, String accountNumber)
            throws SQLException, AccountNotFoundException {

        String sql = "SELECT * FROM accounts WHERE account_number = ? AND active = TRUE FOR UPDATE";
        try (var ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (var rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AccountNotFoundException(accountNumber);
                }
                return new Account(
                        rs.getInt("account_id"),
                        rs.getString("account_number"),
                        rs.getInt("customer_id"),
                        com.banking.model.AccountType.valueOf(rs.getString("account_type")),
                        rs.getBigDecimal("balance"),
                        rs.getBoolean("active"),
                        rs.getTimestamp("created_at").toLocalDateTime());
            }
        }
    }

    private void rollback(Connection conn) {
        if (conn == null) return;
        try {
            conn.rollback();
        } catch (SQLException ex) {
            System.err.println("Warning: rollback failed — " + ex.getMessage());
        }
    }
}
