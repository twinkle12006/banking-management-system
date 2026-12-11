package com.banking.service;

import com.banking.dao.AccountDao;
import com.banking.dao.CustomerDao;
import com.banking.database.ConnectionPool;
import com.banking.exception.*;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock private AccountDao     accountDao;
    @Mock private CustomerDao    customerDao;
    @Mock private ConnectionPool pool;

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountServiceImpl(accountDao, customerDao, pool);
    }

    // ----------------------------------------------------------------
    // openAccount
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Open account — saves account for existing customer")
    void openAccount_validInput_savesAccount() throws BankingException {
        Customer customer = new Customer(1, "Jane", "Doe", "jane@example.com",
                "+44", "addr", "hash", LocalDateTime.now());
        when(customerDao.findById(1)).thenReturn(Optional.of(customer));
        when(accountDao.findByCustomerIdAndType(1, AccountType.SAVINGS))
                .thenReturn(Optional.empty());
        doAnswer(inv -> {
            Account a = inv.getArgument(0);
            a.setAccountId(100);
            return 100;
        }).when(accountDao).save(any(Account.class));

        Account result = accountService.openAccount(1, AccountType.SAVINGS, new BigDecimal("500.00"));

        assertNotNull(result);
        assertEquals(AccountType.SAVINGS, result.getAccountType());
        assertEquals(0, new BigDecimal("500.00").compareTo(result.getBalance()));
        verify(accountDao, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("Open account — unknown customer throws CustomerNotFoundException")
    void openAccount_unknownCustomer_throws() {
        when(customerDao.findById(99)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () ->
                accountService.openAccount(99, AccountType.SAVINGS, BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Open account — duplicate type throws DuplicateAccountException")
    void openAccount_duplicateType_throws() {
        Customer customer = new Customer(1, "Jane", "Doe", "jane@example.com",
                "+44", "addr", "hash", LocalDateTime.now());
        Account existingAccount = new Account("ACC0000001", 1, AccountType.SAVINGS,
                new BigDecimal("1000.00"));

        when(customerDao.findById(1)).thenReturn(Optional.of(customer));
        when(accountDao.findByCustomerIdAndType(1, AccountType.SAVINGS))
                .thenReturn(Optional.of(existingAccount));

        assertThrows(DuplicateAccountException.class, () ->
                accountService.openAccount(1, AccountType.SAVINGS, BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Open account — negative initial deposit throws InvalidAmountException")
    void openAccount_negativeDeposit_throws() {
        Customer customer = new Customer(1, "Jane", "Doe", "jane@example.com",
                "+44", "addr", "hash", LocalDateTime.now());
        when(customerDao.findById(1)).thenReturn(Optional.of(customer));
        when(accountDao.findByCustomerIdAndType(1, AccountType.SAVINGS))
                .thenReturn(Optional.empty());

        assertThrows(InvalidAmountException.class, () ->
                accountService.openAccount(1, AccountType.SAVINGS, new BigDecimal("-100")));
    }

    // ----------------------------------------------------------------
    // getAccount
    // ----------------------------------------------------------------

    @Test
    @DisplayName("getAccount — unknown number throws AccountNotFoundException")
    void getAccount_unknownNumber_throws() {
        when(accountDao.findByAccountNumber("ACC9999999")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () ->
                accountService.getAccount("ACC9999999"));
    }
}
