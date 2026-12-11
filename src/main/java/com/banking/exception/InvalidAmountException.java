package com.banking.exception;

import java.math.BigDecimal;

/**
 * Thrown when a transaction amount is zero, negative, or otherwise invalid.
 */
public class InvalidAmountException extends BankingException {

    public InvalidAmountException(BigDecimal amount) {
        super(String.format("Invalid transaction amount: %.2f. Amount must be greater than zero.", amount));
    }

    public InvalidAmountException(String message) {
        super(message);
    }
}
