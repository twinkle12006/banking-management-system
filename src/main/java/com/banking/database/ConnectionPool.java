package com.banking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A minimal, thread-safe JDBC connection pool.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Singleton pattern</li>
 *   <li>synchronized access to a shared resource</li>
 *   <li>try-with-resources friendly design via {@link PooledConnection}</li>
 * </ul>
 */
public class ConnectionPool {

    private static ConnectionPool instance;

    private final Deque<Connection> available;
    private final int maxSize;

    private ConnectionPool(int maxSize) throws SQLException {
        this.maxSize = maxSize;
        this.available = new ArrayDeque<>(maxSize);

        // Pre-populate the pool
        for (int i = 0; i < maxSize; i++) {
            available.add(createNewConnection());
        }
    }

    /** Returns the singleton pool, creating it on first call. */
    public static synchronized ConnectionPool getInstance() throws SQLException {
        if (instance == null) {
            instance = new ConnectionPool(DatabaseConfig.getPoolSize());
        }
        return instance;
    }

    private Connection createNewConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
    }

    /**
     * Borrows a connection from the pool.
     * If the pool is empty, creates a new physical connection.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (available.isEmpty()) {
            return createNewConnection();
        }
        Connection conn = available.poll();
        // Replace a stale/closed connection
        if (conn == null || conn.isClosed()) {
            conn = createNewConnection();
        }
        return conn;
    }

    /**
     * Returns a connection to the pool.
     * Always reset auto-commit before returning so the next borrower
     * starts in a clean state.
     */
    public synchronized void releaseConnection(Connection conn) {
        if (conn == null) return;
        try {
            if (!conn.isClosed()) {
                conn.setAutoCommit(true);   // reset for next use
                if (available.size() < maxSize) {
                    available.offer(conn);
                } else {
                    conn.close();           // pool full — close the extra
                }
            }
        } catch (SQLException e) {
            // best-effort: log and move on
            System.err.println("Warning: failed to release connection cleanly: " + e.getMessage());
        }
    }

    /** Closes all pooled connections — call on application shutdown. */
    public synchronized void shutdown() {
        for (Connection conn : available) {
            try {
                if (!conn.isClosed()) conn.close();
            } catch (SQLException ignored) {}
        }
        available.clear();
    }
}
