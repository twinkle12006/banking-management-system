package com.banking.exception;

/**
 * Thrown when a PIN / password check fails.
 */
public class AuthenticationException extends BankingException {

    public AuthenticationException() {
        super("Authentication failed: incorrect PIN.");
    }

    public AuthenticationException(String message) {
        super(message);
    }
}
