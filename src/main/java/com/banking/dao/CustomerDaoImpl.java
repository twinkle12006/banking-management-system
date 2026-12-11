package com.banking.dao;

import com.banking.database.ConnectionPool;
import com.banking.model.Customer;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link CustomerDao}.
 *
 * <p>Every SQL statement uses {@link PreparedStatement} to prevent
 * SQL injection.  Connections are always returned to the pool in a
 * finally block so they are never leaked.
 */
public class CustomerDaoImpl implements CustomerDao {

    private final ConnectionPool pool;

    public CustomerDaoImpl(ConnectionPool pool) {
        this.pool = pool;
    }

    // ----------------------------------------------------------------
    // save
    // ----------------------------------------------------------------

    @Override
    public int save(Customer customer) {
        String sql = """
                INSERT INTO customers (first_name, last_name, email, phone, address, pin_hash)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, customer.getFirstName());
                ps.setString(2, customer.getLastName());
                ps.setString(3, customer.getEmail());
                ps.setString(4, customer.getPhone());
                ps.setString(5, customer.getAddress());
                ps.setString(6, customer.getPinHash());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        customer.setCustomerId(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save customer", e);
        } finally {
            pool.releaseConnection(conn);
        }
        throw new RuntimeException("Save customer returned no generated key");
    }

    // ----------------------------------------------------------------
    // findById
    // ----------------------------------------------------------------

    @Override
    public Optional<Customer> findById(int customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find customer by id", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    // ----------------------------------------------------------------
    // findByEmail
    // ----------------------------------------------------------------

    @Override
    public Optional<Customer> findByEmail(String email) {
        String sql = "SELECT * FROM customers WHERE email = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find customer by email", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    // ----------------------------------------------------------------
    // findAll
    // ----------------------------------------------------------------

    @Override
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customers ORDER BY last_name, first_name";
        Connection conn = null;
        List<Customer> results = new ArrayList<>();
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list customers", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return results;
    }

    // ----------------------------------------------------------------
    // update
    // ----------------------------------------------------------------

    @Override
    public boolean update(Customer customer) {
        String sql = """
                UPDATE customers
                SET first_name = ?, last_name = ?, phone = ?, address = ?
                WHERE customer_id = ?
                """;
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, customer.getFirstName());
                ps.setString(2, customer.getLastName());
                ps.setString(3, customer.getPhone());
                ps.setString(4, customer.getAddress());
                ps.setInt(5, customer.getCustomerId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update customer", e);
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ----------------------------------------------------------------
    // updatePinHash
    // ----------------------------------------------------------------

    @Override
    public boolean updatePinHash(int customerId, String newPinHash) {
        String sql = "UPDATE customers SET pin_hash = ? WHERE customer_id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newPinHash);
                ps.setInt(2, customerId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update PIN hash", e);
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ----------------------------------------------------------------
    // delete
    // ----------------------------------------------------------------

    @Override
    public boolean delete(int customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, customerId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete customer", e);
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ----------------------------------------------------------------
    // Helper
    // ----------------------------------------------------------------

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("customer_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("pin_hash"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
