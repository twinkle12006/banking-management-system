package com.banking.exception;

/**
 * Thrown when attempting to create an account that already exists,
 * or when a customer already has an account of the same type.
 */
public class DuplicateAccountException extends BankingException {

    public DuplicateAccountException(String message) {
        super(message);
    }
}
