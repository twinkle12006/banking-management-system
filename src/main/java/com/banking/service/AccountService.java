package com.banking.service;

import com.banking.exception.*;
import com.banking.model.Account;
import com.banking.model.AccountType;

import java.util.List;

/**
 * Service interface for account-related operations.
 */
public interface AccountService {

    /**
     * Open a new account for an existing customer.
     *
     * @throws DuplicateAccountException if the customer already holds an
     *                                   active account of the same type
     * @throws CustomerNotFoundException if {@code customerId} is unknown
     */
    Account openAccount(int customerId, AccountType type, java.math.BigDecimal initialDeposit)
            throws BankingException;

    Account getAccount(String accountNumber) throws AccountNotFoundException;

    List<Account> getAccountsByCustomer(int customerId);

    /**
     * Returns a formatted summary string with total balance across all
     * accounts for the given customer.  Demonstrates a SQL aggregate query.
     */
    String getAccountSummary(int customerId);

    void closeAccount(String accountNumber) throws AccountNotFoundException;
}
