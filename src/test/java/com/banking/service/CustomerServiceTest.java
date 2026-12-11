package com.banking.service;

import com.banking.dao.CustomerDao;
import com.banking.exception.AuthenticationException;
import com.banking.exception.BankingException;
import com.banking.exception.CustomerNotFoundException;
import com.banking.model.Customer;
import com.banking.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CustomerServiceImpl}.
 *
 * <p>Mockito replaces the real database (CustomerDao) with a mock,
 * so these tests run without any database connection.  This is the
 * classic test-doubles / dependency-injection pattern.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerDao customerDao;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerServiceImpl(customerDao);
    }

    // ----------------------------------------------------------------
    // registerCustomer
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Register customer — valid input saves a hashed PIN")
    void register_validInput_savesCustomer() throws BankingException {
        when(customerDao.findByEmail(anyString())).thenReturn(Optional.empty());
        doAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setCustomerId(1);
            return 1;
        }).when(customerDao).save(any(Customer.class));

        Customer result = customerService.registerCustomer(
                "Jane", "Doe", "jane@example.com", "+44 7000 000001", "1 Test St", "1234");

        assertNotNull(result);
        assertEquals("Jane", result.getFirstName());
        assertEquals("jane@example.com", result.getEmail());
        // The raw PIN must NOT be stored
        assertNotEquals("1234", result.getPinHash());
        // The stored hash must verify correctly
        assertTrue(PasswordUtil.verify("1234", result.getPinHash()));

        verify(customerDao, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Register customer — blank first name throws BankingException")
    void register_blankFirstName_throws() {
        assertThrows(BankingException.class, () ->
                customerService.registerCustomer(
                        "", "Doe", "jane@example.com", "+44 7000 000001", "1 Test St", "1234"));
    }

    @Test
    @DisplayName("Register customer — invalid email throws BankingException")
    void register_invalidEmail_throws() {
        assertThrows(BankingException.class, () ->
                customerService.registerCustomer(
                        "Jane", "Doe", "not-an-email", "+44 7000 000001", "1 Test St", "1234"));
    }

    @Test
    @DisplayName("Register customer — PIN shorter than 4 digits throws BankingException")
    void register_shortPin_throws() {
        assertThrows(BankingException.class, () ->
                customerService.registerCustomer(
                        "Jane", "Doe", "jane@example.com", "+44 7000 000001", "1 Test St", "12"));
    }

    @Test
    @DisplayName("Register customer — duplicate email throws BankingException")
    void register_duplicateEmail_throws() {
        Customer existing = new Customer(1, "Old", "User", "jane@example.com",
                "123", "addr", "hash", LocalDateTime.now());
        when(customerDao.findByEmail("jane@example.com")).thenReturn(Optional.of(existing));

        assertThrows(BankingException.class, () ->
                customerService.registerCustomer(
                        "Jane", "Doe", "jane@example.com", "+44 7000 000001", "1 Test St", "1234"));
    }

    // ----------------------------------------------------------------
    // login
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Login — correct credentials return the customer")
    void login_correctCredentials_returnsCustomer() throws Exception {
        String hash = PasswordUtil.hash("5678");
        Customer stored = new Customer(1, "Jane", "Doe", "jane@example.com",
                "+44", "addr", hash, LocalDateTime.now());
        when(customerDao.findByEmail("jane@example.com")).thenReturn(Optional.of(stored));

        Customer result = customerService.login("jane@example.com", "5678");
        assertEquals(1, result.getCustomerId());
    }

    @Test
    @DisplayName("Login — wrong PIN throws AuthenticationException")
    void login_wrongPin_throws() {
        String hash = PasswordUtil.hash("5678");
        Customer stored = new Customer(1, "Jane", "Doe", "jane@example.com",
                "+44", "addr", hash, LocalDateTime.now());
        when(customerDao.findByEmail("jane@example.com")).thenReturn(Optional.of(stored));

        assertThrows(AuthenticationException.class, () ->
                customerService.login("jane@example.com", "0000"));
    }

    @Test
    @DisplayName("Login — unknown email throws CustomerNotFoundException")
    void login_unknownEmail_throws() {
        when(customerDao.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () ->
                customerService.login("nobody@example.com", "1234"));
    }

    // ----------------------------------------------------------------
    // changePin
    // ----------------------------------------------------------------

    @Test
    @DisplayName("changePin — correct old PIN updates the hash in the database")
    void changePin_correctOldPin_updatesHash() throws Exception {
        String oldHash = PasswordUtil.hash("1234");
        Customer stored = new Customer(1, "Jane", "Doe", "jane@example.com",
                "+44", "addr", oldHash, LocalDateTime.now());
        when(customerDao.findById(1)).thenReturn(Optional.of(stored));
        when(customerDao.updatePinHash(eq(1), anyString())).thenReturn(true);

        customerService.changePin(1, "1234", "5678");

        verify(customerDao, times(1)).updatePinHash(eq(1), anyString());
    }

    @Test
    @DisplayName("changePin — wrong old PIN throws AuthenticationException")
    void changePin_wrongOldPin_throws() {
        String oldHash = PasswordUtil.hash("1234");
        Customer stored = new Customer(1, "Jane", "Doe", "jane@example.com",
                "+44", "addr", oldHash, LocalDateTime.now());
        when(customerDao.findById(1)).thenReturn(Optional.of(stored));

        assertThrows(AuthenticationException.class, () ->
                customerService.changePin(1, "0000", "5678"));

        verify(customerDao, never()).updatePinHash(anyInt(), anyString());
    }
}
