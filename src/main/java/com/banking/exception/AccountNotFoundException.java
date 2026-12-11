package com.banking.exception;

/**
 * Thrown when a requested account does not exist in the database.
 */
public class AccountNotFoundException extends BankingException {

    public AccountNotFoundException(String accountNumber) {
        super("Account not found: " + accountNumber);
    }
}
