package com.banking.util;

import com.banking.exception.InvalidAmountException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Stateless helper with validation methods used in both the service
 * layer and the UI layer.
 *
 * <p>Centralising validation here means rules are defined once and
 * applied consistently (DRY principle).
 */
public class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9 \\-().]{7,20}$");

    private static final int PIN_MIN_LENGTH = 4;
    private static final int PIN_MAX_LENGTH = 6;

    // ----------------------------------------------------------------
    // Amount validation
    // ----------------------------------------------------------------

    /**
     * Throws {@link InvalidAmountException} if {@code amount} is null,
     * zero, or negative.
     */
    public static void validateAmount(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(
                    amount == null ? BigDecimal.ZERO : amount);
        }
    }

    // ----------------------------------------------------------------
    // Field validation
    // ----------------------------------------------------------------

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidPin(String pin) {
        if (pin == null) return false;
        return pin.length() >= PIN_MIN_LENGTH
                && pin.length() <= PIN_MAX_LENGTH
                && pin.matches("\\d+");
    }

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private InputValidator() {}
}
