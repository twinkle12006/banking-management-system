package com.banking.model;

/**
 * Enum representing the two supported account types.
 * Using an enum prevents invalid string values from ever
 * entering the system (type-safe constant set).
 */
public enum AccountType {
    SAVINGS("Savings Account"),
    CURRENT("Current Account");

    private final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
