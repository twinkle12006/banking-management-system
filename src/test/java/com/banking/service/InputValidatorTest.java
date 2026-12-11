package com.banking.service;

import com.banking.exception.InvalidAmountException;
import com.banking.util.InputValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link InputValidator}.
 */
class InputValidatorTest {

    // ----------------------------------------------------------------
    // validateAmount
    // ----------------------------------------------------------------

    @Test
    @DisplayName("validateAmount — positive value does not throw")
    void validateAmount_positive_ok() {
        assertDoesNotThrow(() -> InputValidator.validateAmount(new BigDecimal("0.01")));
    }

    @Test
    @DisplayName("validateAmount — zero throws InvalidAmountException")
    void validateAmount_zero_throws() {
        assertThrows(InvalidAmountException.class, () ->
                InputValidator.validateAmount(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("validateAmount — negative throws InvalidAmountException")
    void validateAmount_negative_throws() {
        assertThrows(InvalidAmountException.class, () ->
                InputValidator.validateAmount(new BigDecimal("-1")));
    }

    @Test
    @DisplayName("validateAmount — null throws InvalidAmountException")
    void validateAmount_null_throws() {
        assertThrows(InvalidAmountException.class, () ->
                InputValidator.validateAmount(null));
    }

    // ----------------------------------------------------------------
    // isValidEmail
    // ----------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"user@example.com", "a.b+c@sub.domain.org"})
    @DisplayName("isValidEmail — valid addresses return true")
    void isValidEmail_valid(String email) {
        assertTrue(InputValidator.isValidEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"not-an-email", "@domain.com", "user@", ""})
    @DisplayName("isValidEmail — invalid addresses return false")
    void isValidEmail_invalid(String email) {
        assertFalse(InputValidator.isValidEmail(email));
    }

    // ----------------------------------------------------------------
    // isValidPin
    // ----------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"1234", "12345", "123456"})
    @DisplayName("isValidPin — 4-6 digit PINs are valid")
    void isValidPin_valid(String pin) {
        assertTrue(InputValidator.isValidPin(pin));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "1234567", "abcd", ""})
    @DisplayName("isValidPin — too short, too long, or non-numeric PINs are invalid")
    void isValidPin_invalid(String pin) {
        assertFalse(InputValidator.isValidPin(pin));
    }
}
