package com.banking.exception;

/**
 * Base checked exception for the banking system.
 * All domain-specific exceptions extend this class so callers
 * can catch either the specific type or the base type.
 */
public class BankingException extends Exception {

    public BankingException(String message) {
        super(message);
    }

    public BankingException(String message, Throwable cause) {
        super(message, cause);
    }
}
