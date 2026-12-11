package com.banking.ui;

import com.banking.dao.*;
import com.banking.database.ConnectionPool;
import com.banking.service.*;
import com.banking.util.AccountNumberGenerator;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Application entry point.
 *
 * <p>Responsibilities:
 * <ol>
 *   <li>Establish the connection pool.</li>
 *   <li>Seed the account number generator from the database.</li>
 *   <li>Wire together DAOs, services, and the console menu.</li>
 *   <li>Start the UI loop.</li>
 * </ol>
 *
 * <p>All dependency wiring is done here (manual dependency injection —
 * no framework required), keeping every other class easy to test.
 */
public class BankingApp {

    public static void main(String[] args) {
        try {
            // 1. Initialise the connection pool (reads application.properties)
            ConnectionPool pool = ConnectionPool.getInstance();

            // 2. Seed account number generator so numbers never repeat
            seedAccountNumberGenerator(pool);

            // 3. Build DAOs
            CustomerDao    customerDao    = new CustomerDaoImpl(pool);
            AccountDao     accountDao     = new AccountDaoImpl(pool);
            TransactionDao transactionDao = new TransactionDaoImpl(pool);

            // 4. Build services
            CustomerService    customerService    = new CustomerServiceImpl(customerDao);
            AccountService     accountService     = new AccountServiceImpl(accountDao, customerDao, pool);
            TransactionService transactionService = new TransactionServiceImpl(accountDao, transactionDao, pool);

            // 5. Launch UI
            new ConsoleMenu(customerService, accountService, transactionService).start();

        } catch (Exception e) {
            System.err.println("Fatal startup error: " + e.getMessage());
            System.err.println("Ensure MySQL is running and application.properties is configured correctly.");
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Reads the highest account sequence number from the database so the
     * in-memory generator does not reuse numbers after a restart.
     */
    private static void seedAccountNumberGenerator(ConnectionPool pool) throws SQLException {
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                         "SELECT MAX(CAST(SUBSTRING(account_number, 4) AS UNSIGNED)) " +
                         "FROM accounts")) {
                if (rs.next() && rs.getObject(1) != null) {
                    AccountNumberGenerator.seed(rs.getInt(1));
                }
            }
        } finally {
            pool.releaseConnection(conn);
        }
    }
}
