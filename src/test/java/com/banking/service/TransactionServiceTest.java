package com.banking.service;

import com.banking.dao.AccountDao;
import com.banking.dao.TransactionDao;
import com.banking.database.ConnectionPool;
import com.banking.exception.*;
import com.banking.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TransactionServiceImpl}.
 *
 * <p>Because the service calls {@code conn.prepareStatement()} directly
 * (for the SELECT … FOR UPDATE lock), we stub the JDBC Connection and
 * PreparedStatement chain via Mockito.
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private AccountDao     accountDao;
    @Mock private TransactionDao transactionDao;
    @Mock private ConnectionPool pool;
    @Mock private Connection     conn;
    @Mock private PreparedStatement ps;
    @Mock private ResultSet      rs;

    private TransactionService transactionService;

    // A reusable account with £1000 balance
    private static final String ACC_A = "ACC0000001";
    private static final String ACC_B = "ACC0000002";

    @BeforeEach
    void setUp() throws SQLException {
        transactionService = new TransactionServiceImpl(accountDao, transactionDao, pool);

        // Pool always returns our mock connection
        when(pool.getConnection()).thenReturn(conn);

        // conn.prepareStatement(...) always returns our mock ps
        when(conn.prepareStatement(anyString())).thenReturn(ps);
        when(conn.prepareStatement(anyString(), anyInt())).thenReturn(ps);

        // ps.executeQuery() returns our mock ResultSet
        when(ps.executeQuery()).thenReturn(rs);
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private void stubAccountRow(String accountNumber, BigDecimal balance) throws SQLException {
        when(rs.next()).thenReturn(true);
        when(rs.getInt("account_id")).thenReturn(1);
        when(rs.getString("account_number")).thenReturn(accountNumber);
        when(rs.getInt("customer_id")).thenReturn(1);
        when(rs.getString("account_type")).thenReturn("SAVINGS");
        when(rs.getBigDecimal("balance")).thenReturn(balance);
        when(rs.getBoolean("active")).thenReturn(true);
        when(rs.getTimestamp("created_at"))
                .thenReturn(Timestamp.valueOf(LocalDateTime.now()));
    }

    // ----------------------------------------------------------------
    // deposit
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Deposit — valid amount updates balance and returns transaction")
    void deposit_validAmount_returnsTransaction() throws Exception {
        stubAccountRow(ACC_A, new BigDecimal("1000.00"));
        when(accountDao.updateBalance(eq(conn), eq(ACC_A), any())).thenReturn(true);
        when(transactionDao.save(eq(conn), any(Transaction.class))).thenReturn(1);

        Transaction txn = transactionService.deposit(ACC_A, new BigDecimal("200.00"));

        assertNotNull(txn);
        assertEquals(0, new BigDecimal("1200.00").compareTo(txn.getBalanceAfter()));
        assertEquals(TransactionType.DEPOSIT, txn.getType());
        verify(conn).commit();
    }

    @Test
    @DisplayName("Deposit — zero amount throws InvalidAmountException")
    void deposit_zeroAmount_throws() {
        assertThrows(InvalidAmountException.class, () ->
                transactionService.deposit(ACC_A, BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Deposit — negative amount throws InvalidAmountException")
    void deposit_negativeAmount_throws() {
        assertThrows(InvalidAmountException.class, () ->
                transactionService.deposit(ACC_A, new BigDecimal("-50")));
    }

    // ----------------------------------------------------------------
    // withdraw
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Withdraw — valid amount deducts balance and returns transaction")
    void withdraw_validAmount_returnsTransaction() throws Exception {
        stubAccountRow(ACC_A, new BigDecimal("1000.00"));
        when(accountDao.updateBalance(eq(conn), eq(ACC_A), any())).thenReturn(true);
        when(transactionDao.save(eq(conn), any(Transaction.class))).thenReturn(1);

        Transaction txn = transactionService.withdraw(ACC_A, new BigDecimal("300.00"));

        assertNotNull(txn);
        assertEquals(0, new BigDecimal("700.00").compareTo(txn.getBalanceAfter()));
        assertEquals(TransactionType.WITHDRAWAL, txn.getType());
        verify(conn).commit();
    }

    @Test
    @DisplayName("Withdraw — insufficient balance throws InsufficientFundsException")
    void withdraw_insufficientFunds_throws() throws Exception {
        stubAccountRow(ACC_A, new BigDecimal("100.00"));

        assertThrows(InsufficientFundsException.class, () ->
                transactionService.withdraw(ACC_A, new BigDecimal("500.00")));

        verify(conn).rollback();
    }

    @Test
    @DisplayName("Withdraw — zero amount throws InvalidAmountException before any DB call")
    void withdraw_zeroAmount_throws() {
        assertThrows(InvalidAmountException.class, () ->
                transactionService.withdraw(ACC_A, BigDecimal.ZERO));
        // No DB call should have been made
        verifyNoInteractions(conn);
    }

    // ----------------------------------------------------------------
    // transfer
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Transfer — same account number throws BankingException")
    void transfer_sameAccount_throws() {
        assertThrows(BankingException.class, () ->
                transactionService.transfer(ACC_A, ACC_A, new BigDecimal("100")));
    }

    @Test
    @DisplayName("Transfer — insufficient source balance rolls back and throws")
    void transfer_insufficientFunds_rollsBackAndThrows() throws Exception {
        // Both SELECT FOR UPDATE calls go through the same stubbed ps/rs
        // We use an Answer to vary the balance returned on successive calls
        final int[] callCount = {0};
        when(rs.next()).thenReturn(true);
        when(rs.getInt("account_id")).thenAnswer(inv -> ++callCount[0]);
        when(rs.getString("account_number")).thenAnswer(inv ->
                callCount[0] == 1 ? ACC_A : ACC_B);
        when(rs.getInt("customer_id")).thenReturn(1);
        when(rs.getString("account_type")).thenReturn("SAVINGS");
        when(rs.getBigDecimal("balance")).thenAnswer(inv ->
                callCount[0] == 1 ? new BigDecimal("50.00") : new BigDecimal("1000.00"));
        when(rs.getBoolean("active")).thenReturn(true);
        when(rs.getTimestamp("created_at"))
                .thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        assertThrows(InsufficientFundsException.class, () ->
                transactionService.transfer(ACC_A, ACC_B, new BigDecimal("500.00")));

        verify(conn).rollback();
        verify(accountDao, never()).updateBalance(any(), any(), any());
    }

    @Test
    @DisplayName("Transfer — valid transfer commits two transaction records")
    void transfer_valid_commitsTwoTransactions() throws Exception {
        final int[] callCount = {0};
        when(rs.next()).thenReturn(true);
        when(rs.getInt("account_id")).thenAnswer(inv -> ++callCount[0]);
        when(rs.getString("account_number")).thenAnswer(inv ->
                callCount[0] == 1 ? ACC_A : ACC_B);
        when(rs.getInt("customer_id")).thenReturn(1);
        when(rs.getString("account_type")).thenReturn("SAVINGS");
        when(rs.getBigDecimal("balance")).thenAnswer(inv ->
                callCount[0] == 1 ? new BigDecimal("1000.00") : new BigDecimal("500.00"));
        when(rs.getBoolean("active")).thenReturn(true);
        when(rs.getTimestamp("created_at"))
                .thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        when(accountDao.updateBalance(eq(conn), anyString(), any())).thenReturn(true);
        when(transactionDao.save(eq(conn), any(Transaction.class))).thenReturn(1);

        transactionService.transfer(ACC_A, ACC_B, new BigDecimal("200.00"));

        verify(conn).commit();
        // Two updateBalance calls (debit + credit)
        verify(accountDao, times(2)).updateBalance(eq(conn), anyString(), any());
        // Two transaction records (TRANSFER_OUT + TRANSFER_IN)
        verify(transactionDao, times(2)).save(eq(conn), any(Transaction.class));
    }
}
