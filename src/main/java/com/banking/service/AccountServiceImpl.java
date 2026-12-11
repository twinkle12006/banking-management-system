package com.banking.service;

import com.banking.dao.AccountDao;
import com.banking.dao.CustomerDao;
import com.banking.database.ConnectionPool;
import com.banking.exception.*;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.util.AccountNumberGenerator;
import com.banking.util.InputValidator;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business-logic implementation of {@link AccountService}.
 */
public class AccountServiceImpl implements AccountService {

    private final AccountDao accountDao;
    private final CustomerDao customerDao;
    private final ConnectionPool pool;

    public AccountServiceImpl(AccountDao accountDao,
                               CustomerDao customerDao,
                               ConnectionPool pool) {
        this.accountDao  = accountDao;
        this.customerDao = customerDao;
        this.pool        = pool;
    }

    // ----------------------------------------------------------------
    // openAccount
    // ----------------------------------------------------------------

    @Override
    public Account openAccount(int customerId, AccountType type, BigDecimal initialDeposit)
            throws BankingException {

        // Customer must exist
        customerDao.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(String.valueOf(customerId)));

        // Prevent duplicate account type per customer
        if (accountDao.findByCustomerIdAndType(customerId, type).isPresent()) {
            throw new DuplicateAccountException(
                    "Customer already has an active " + type.getDisplayName() + ".");
        }

        // Initial deposit must be non-negative (zero is allowed for account opening)
        if (initialDeposit != null && initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Initial deposit cannot be negative.");
        }

        BigDecimal deposit = (initialDeposit == null) ? BigDecimal.ZERO : initialDeposit;
        String accountNumber = AccountNumberGenerator.generate();
        Account account = new Account(accountNumber, customerId, type, deposit);
        accountDao.save(account);
        return account;
    }

    // ----------------------------------------------------------------
    // getAccount
    // ----------------------------------------------------------------

    @Override
    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        return accountDao.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    // ----------------------------------------------------------------
    // getAccountsByCustomer
    // ----------------------------------------------------------------

    @Override
    public List<Account> getAccountsByCustomer(int customerId) {
        return accountDao.findByCustomerId(customerId);
    }

    // ----------------------------------------------------------------
    // getAccountSummary  — demonstrates aggregate + stream usage
    // ----------------------------------------------------------------

    @Override
    public String getAccountSummary(int customerId) {
        List<Account> accounts = accountDao.findByCustomerId(customerId);

        // Java Streams: filter active, sum balances
        BigDecimal totalBalance = accounts.stream()
                .filter(Account::isActive)
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long activeCount = accounts.stream().filter(Account::isActive).count();

        String accountList = accounts.stream()
                .filter(Account::isActive)
                .map(a -> String.format("  %s (%s) — Balance: %.2f",
                        a.getAccountNumber(), a.getAccountType().getDisplayName(), a.getBalance()))
                .collect(Collectors.joining("\n"));

        return String.format(
                "Customer id %d: %d active account(s)\n%s\n  TOTAL: %.2f",
                customerId, activeCount, accountList, totalBalance);
    }

    // ----------------------------------------------------------------
    // closeAccount
    // ----------------------------------------------------------------

    @Override
    public void closeAccount(String accountNumber) throws AccountNotFoundException {
        Account account = getAccount(accountNumber);
        accountDao.deactivate(account.getAccountId());
    }
}
