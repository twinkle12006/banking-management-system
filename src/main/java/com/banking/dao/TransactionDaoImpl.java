package com.banking.dao;

import com.banking.database.ConnectionPool;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link TransactionDao}.
 *
 * <p>The {@code save} method intentionally does NOT obtain its own
 * connection — the caller (the service layer) owns the connection
 * and controls the transaction boundary.
 */
public class TransactionDaoImpl implements TransactionDao {

    private final ConnectionPool pool;

    public TransactionDaoImpl(ConnectionPool pool) {
        this.pool = pool;
    }

    // ----------------------------------------------------------------
    // save  (uses caller-supplied connection)
    // ----------------------------------------------------------------

    @Override
    public int save(Connection conn, Transaction txn) {
        String sql = """
                INSERT INTO transactions
                    (account_id, transaction_type, amount, balance_after, description, related_account_number)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, txn.getAccountId());
            ps.setString(2, txn.getType().name());
            ps.setBigDecimal(3, txn.getAmount());
            ps.setBigDecimal(4, txn.getBalanceAfter());
            ps.setString(5, txn.getDescription());
            ps.setString(6, txn.getRelatedAccountNumber());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    txn.setTransactionId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction", e);
        }
        throw new RuntimeException("Save transaction returned no generated key");
    }

    // ----------------------------------------------------------------
    // findByAccountId
    // ----------------------------------------------------------------

    @Override
    public List<Transaction> findByAccountId(int accountId) {
        String sql = """
                SELECT t.*, a.account_number
                FROM transactions t
                JOIN accounts a ON t.account_id = a.account_id
                WHERE t.account_id = ?
                ORDER BY t.transaction_date DESC
                """;
        return query(sql, ps -> ps.setInt(1, accountId));
    }

    // ----------------------------------------------------------------
    // findByAccountNumber
    // ----------------------------------------------------------------

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        String sql = """
                SELECT t.*, a.account_number
                FROM transactions t
                JOIN accounts a ON t.account_id = a.account_id
                WHERE a.account_number = ?
                ORDER BY t.transaction_date DESC
                """;
        return query(sql, ps -> ps.setString(1, accountNumber));
    }

    // ----------------------------------------------------------------
    // findRecent
    // ----------------------------------------------------------------

    @Override
    public List<Transaction> findRecent(int limit) {
        String sql = """
                SELECT t.*, a.account_number
                FROM transactions t
                JOIN accounts a ON t.account_id = a.account_id
                ORDER BY t.transaction_date DESC
                LIMIT ?
                """;
        return query(sql, ps -> ps.setInt(1, limit));
    }

    // ----------------------------------------------------------------
    // Generic query helper — demonstrates functional interface usage
    // ----------------------------------------------------------------

    @FunctionalInterface
    private interface ParamSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    private List<Transaction> query(String sql, ParamSetter setter) {
        Connection conn = null;
        List<Transaction> results = new ArrayList<>();
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                setter.set(ps);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Transaction query failed", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return results;
    }

    // ----------------------------------------------------------------
    // Helper
    // ----------------------------------------------------------------

    private Transaction mapRow(ResultSet rs) throws SQLException {
        String related = rs.getString("related_account_number");
        return new Transaction(
                rs.getInt("transaction_id"),
                rs.getInt("account_id"),
                rs.getString("account_number"),
                TransactionType.valueOf(rs.getString("transaction_type")),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("balance_after"),
                rs.getString("description"),
                related,
                rs.getTimestamp("transaction_date").toLocalDateTime()
        );
    }
}
