package com.banking.exception;

/**
 * Thrown when a customer lookup yields no result.
 */
public class CustomerNotFoundException extends BankingException {

    public CustomerNotFoundException(String identifier) {
        super("Customer not found: " + identifier);
    }
}
