package com.banking.exception;

import java.math.BigDecimal;

/**
 * Thrown when a withdrawal or transfer would push the balance below zero.
 */
public class InsufficientFundsException extends BankingException {

    private final BigDecimal currentBalance;
    private final BigDecimal requestedAmount;

    public InsufficientFundsException(BigDecimal currentBalance, BigDecimal requestedAmount) {
        super(String.format(
                "Insufficient funds: balance is %.2f but %.2f was requested.",
                currentBalance, requestedAmount));
        this.currentBalance   = currentBalance;
        this.requestedAmount  = requestedAmount;
    }

    public BigDecimal getCurrentBalance()  { return currentBalance; }
    public BigDecimal getRequestedAmount() { return requestedAmount; }
}
