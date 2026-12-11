package com.banking.dao;

import com.banking.database.ConnectionPool;
import com.banking.model.Account;
import com.banking.model.AccountType;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link AccountDao}.
 */
public class AccountDaoImpl implements AccountDao {

    private final ConnectionPool pool;

    public AccountDaoImpl(ConnectionPool pool) {
        this.pool = pool;
    }

    // ----------------------------------------------------------------
    // save
    // ----------------------------------------------------------------

    @Override
    public int save(Account account) {
        String sql = """
                INSERT INTO accounts (account_number, customer_id, account_type, balance, active)
                VALUES (?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, account.getAccountNumber());
                ps.setInt(2, account.getCustomerId());
                ps.setString(3, account.getAccountType().name());
                ps.setBigDecimal(4, account.getBalance());
                ps.setBoolean(5, account.isActive());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        account.setAccountId(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save account", e);
        } finally {
            pool.releaseConnection(conn);
        }
        throw new RuntimeException("Save account returned no generated key");
    }

    // ----------------------------------------------------------------
    // findById
    // ----------------------------------------------------------------

    @Override
    public Optional<Account> findById(int accountId) {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, accountId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find account by id", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    // ----------------------------------------------------------------
    // findByAccountNumber
    // ----------------------------------------------------------------

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find account by number", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    // ----------------------------------------------------------------
    // findByCustomerId
    // ----------------------------------------------------------------

    @Override
    public List<Account> findByCustomerId(int customerId) {
        String sql = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY created_at";
        Connection conn = null;
        List<Account> results = new ArrayList<>();
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) results.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find accounts for customer", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return results;
    }

    // ----------------------------------------------------------------
    // findByCustomerIdAndType
    // ----------------------------------------------------------------

    @Override
    public Optional<Account> findByCustomerIdAndType(int customerId, AccountType type) {
        String sql = "SELECT * FROM accounts WHERE customer_id = ? AND account_type = ? AND active = TRUE";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, customerId);
                ps.setString(2, type.name());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find account by customer and type", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    // ----------------------------------------------------------------
    // updateBalance  — uses the caller-supplied connection so it can
    //                   participate in a service-layer transaction
    // ----------------------------------------------------------------

    @Override
    public boolean updateBalance(Connection conn, String accountNumber, BigDecimal newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ? AND active = TRUE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update balance for " + accountNumber, e);
        }
        // NOTE: we do NOT release the connection here — the caller owns it.
    }

    // ----------------------------------------------------------------
    // deactivate
    // ----------------------------------------------------------------

    @Override
    public boolean deactivate(int accountId) {
        String sql = "UPDATE accounts SET active = FALSE WHERE account_id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, accountId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to deactivate account", e);
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ----------------------------------------------------------------
    // Helper
    // ----------------------------------------------------------------

    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("account_id"),
                rs.getString("account_number"),
                rs.getInt("customer_id"),
                AccountType.valueOf(rs.getString("account_type")),
                rs.getBigDecimal("balance"),
                rs.getBoolean("active"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
