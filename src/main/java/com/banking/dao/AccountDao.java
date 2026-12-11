package com.banking.dao;

import com.banking.model.Account;
import com.banking.model.AccountType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * Data-Access interface for {@link Account} entities.
 *
 * <p>Methods that must participate in a larger JDBC transaction accept
 * an explicit {@link Connection} parameter.  This lets the service
 * layer pass the same connection (with autoCommit=false) to multiple
 * DAO calls, keeping them inside a single atomic unit of work.
 */
public interface AccountDao {

    /** Persist a new account and return its auto-generated id. */
    int save(Account account);

    Optional<Account> findById(int accountId);

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findByCustomerId(int customerId);

    /** Used to prevent a customer from opening two accounts of the same type. */
    Optional<Account> findByCustomerIdAndType(int customerId, AccountType type);

    /**
     * Update the balance for one account within an existing transaction.
     *
     * @param conn    the connection whose transaction this update joins
     * @param accountNumber  the account to update
     * @param newBalance     the balance to store
     */
    boolean updateBalance(Connection conn, String accountNumber, BigDecimal newBalance);

    boolean deactivate(int accountId);
}
