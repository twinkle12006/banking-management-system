package com.banking.ui;

import com.banking.exception.*;
import com.banking.model.*;
import com.banking.service.AccountService;
import com.banking.service.CustomerService;
import com.banking.service.TransactionService;
import com.banking.util.TablePrinter;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based user interface.
 *
 * <p>Keeps all presentation logic here, away from business logic.
 * The menu loops until the user exits.
 */
public class ConsoleMenu {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CustomerService    customerService;
    private final AccountService     accountService;
    private final TransactionService transactionService;
    private final Scanner            scanner;

    private Customer loggedInCustomer = null;

    public ConsoleMenu(CustomerService customerService,
                       AccountService accountService,
                       TransactionService transactionService) {
        this.customerService    = customerService;
        this.accountService     = accountService;
        this.transactionService = transactionService;
        this.scanner            = new Scanner(System.in);
    }

    // ----------------------------------------------------------------
    // Entry point
    // ----------------------------------------------------------------

    public void start() {
        printBanner();
        while (true) {
            if (loggedInCustomer == null) {
                showGuestMenu();
            } else {
                showMainMenu();
            }
        }
    }

    // ================================================================
    // GUEST MENU
    // ================================================================

    private void showGuestMenu() {
        System.out.println("\n╔═══════════════════════════════╗");
        System.out.println("║         MAIN MENU             ║");
        System.out.println("╠═══════════════════════════════╣");
        System.out.println("║  1. Register new customer     ║");
        System.out.println("║  2. Login                     ║");
        System.out.println("║  0. Exit                      ║");
        System.out.println("╚═══════════════════════════════╝");
        System.out.print("Select option: ");

        switch (readLine()) {
            case "1" -> handleRegister();
            case "2" -> handleLogin();
            case "0" -> exitApp();
            default  -> System.out.println("Invalid option. Please try again.");
        }
    }

    // ================================================================
    // MAIN (authenticated) MENU
    // ================================================================

    private void showMainMenu() {
        System.out.printf("%n╔══════════════════════════════════════╗%n");
        System.out.printf("║  Welcome, %-27s ║%n", loggedInCustomer.getFirstName());
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  ACCOUNT                             ║");
        System.out.println("║  1. Open new account                 ║");
        System.out.println("║  2. View my accounts                 ║");
        System.out.println("║  3. Account summary                  ║");
        System.out.println("║                                      ║");
        System.out.println("║  BANKING                             ║");
        System.out.println("║  4. Deposit                          ║");
        System.out.println("║  5. Withdraw                         ║");
        System.out.println("║  6. Transfer funds                   ║");
        System.out.println("║  7. Transaction history              ║");
        System.out.println("║                                      ║");
        System.out.println("║  PROFILE                             ║");
        System.out.println("║  8. Update my details                ║");
        System.out.println("║  9. Change PIN                       ║");
        System.out.println("║                                      ║");
        System.out.println("║  0. Logout                           ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("Select option: ");

        switch (readLine()) {
            case "1" -> handleOpenAccount();
            case "2" -> handleViewAccounts();
            case "3" -> handleAccountSummary();
            case "4" -> handleDeposit();
            case "5" -> handleWithdraw();
            case "6" -> handleTransfer();
            case "7" -> handleTransactionHistory();
            case "8" -> handleUpdateDetails();
            case "9" -> handleChangePin();
            case "0" -> handleLogout();
            default  -> System.out.println("Invalid option. Please try again.");
        }
    }

    // ================================================================
    // Handlers
    // ================================================================

    private void handleRegister() {
        System.out.println("\n--- Register New Customer ---");
        System.out.print("First name    : "); String firstName = readLine();
        System.out.print("Last name     : "); String lastName  = readLine();
        System.out.print("Email         : "); String email     = readLine();
        System.out.print("Phone         : "); String phone     = readLine();
        System.out.print("Address       : "); String address   = readLine();
        System.out.print("PIN (4–6 digits): "); String pin     = readLine();

        try {
            Customer c = customerService.registerCustomer(
                    firstName, lastName, email, phone, address, pin);
            System.out.printf("%nCustomer registered successfully!  ID: %d%n", c.getCustomerId());
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleLogin() {
        System.out.println("\n--- Login ---");
        System.out.print("Email : "); String email = readLine();
        System.out.print("PIN   : "); String pin   = readLine();

        try {
            loggedInCustomer = customerService.login(email, pin);
            System.out.println("Login successful. Welcome, " + loggedInCustomer.getFullName() + "!");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleOpenAccount() {
        System.out.println("\n--- Open New Account ---");
        System.out.println("Account type:");
        System.out.println("  1. Savings");
        System.out.println("  2. Current");
        System.out.print("Select: ");
        String choice = readLine();

        AccountType type = switch (choice) {
            case "1" -> AccountType.SAVINGS;
            case "2" -> AccountType.CURRENT;
            default  -> null;
        };
        if (type == null) { System.out.println("Invalid account type."); return; }

        System.out.print("Initial deposit amount (0 for none): ");
        BigDecimal deposit = readAmount();
        if (deposit == null) return;

        try {
            Account account = accountService.openAccount(
                    loggedInCustomer.getCustomerId(), type, deposit);
            System.out.printf("%nAccount opened!  Number: %s  Balance: %.2f%n",
                    account.getAccountNumber(), account.getBalance());
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleViewAccounts() {
        List<Account> accounts = accountService.getAccountsByCustomer(
                loggedInCustomer.getCustomerId());

        if (accounts.isEmpty()) {
            System.out.println("You have no accounts yet.");
            return;
        }

        List<String> headers = List.of("Account Number", "Type", "Balance", "Status");
        List<List<String>> rows = new ArrayList<>();
        for (Account a : accounts) {
            rows.add(List.of(
                    a.getAccountNumber(),
                    a.getAccountType().getDisplayName(),
                    String.format("%.2f", a.getBalance()),
                    a.isActive() ? "Active" : "Closed"
            ));
        }
        System.out.println();
        TablePrinter.print(headers, rows);
    }

    private void handleAccountSummary() {
        System.out.println();
        System.out.println(accountService.getAccountSummary(
                loggedInCustomer.getCustomerId()));
    }

    private void handleDeposit() {
        System.out.println("\n--- Deposit ---");
        String accountNumber = promptAccountNumber();
        if (accountNumber == null) return;

        System.out.print("Amount: ");
        BigDecimal amount = readAmount();
        if (amount == null) return;

        try {
            Transaction txn = transactionService.deposit(accountNumber, amount);
            System.out.printf("Deposit successful.  New balance: %.2f%n", txn.getBalanceAfter());
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleWithdraw() {
        System.out.println("\n--- Withdraw ---");
        String accountNumber = promptAccountNumber();
        if (accountNumber == null) return;

        System.out.print("Amount: ");
        BigDecimal amount = readAmount();
        if (amount == null) return;

        try {
            Transaction txn = transactionService.withdraw(accountNumber, amount);
            System.out.printf("Withdrawal successful.  New balance: %.2f%n", txn.getBalanceAfter());
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleTransfer() {
        System.out.println("\n--- Transfer Funds ---");
        System.out.print("From account number: ");
        String from = readLine().toUpperCase();
        System.out.print("To account number  : ");
        String to = readLine().toUpperCase();
        System.out.print("Amount             : ");
        BigDecimal amount = readAmount();
        if (amount == null) return;

        try {
            transactionService.transfer(from, to, amount);
            System.out.printf("Transfer of %.2f from %s to %s completed successfully.%n",
                    amount, from, to);
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleTransactionHistory() {
        System.out.println("\n--- Transaction History ---");
        String accountNumber = promptAccountNumber();
        if (accountNumber == null) return;

        try {
            List<Transaction> history = transactionService.getTransactionHistory(accountNumber);
            if (history.isEmpty()) {
                System.out.println("No transactions found for this account.");
                return;
            }

            List<String> headers = List.of("ID", "Date", "Type", "Amount", "Balance After", "Description");
            List<List<String>> rows = new ArrayList<>();
            for (Transaction t : history) {
                rows.add(List.of(
                        String.valueOf(t.getTransactionId()),
                        t.getTransactionDate().format(DATE_FMT),
                        t.getType().getDisplayName(),
                        String.format("%.2f", t.getAmount()),
                        String.format("%.2f", t.getBalanceAfter()),
                        t.getDescription() != null ? t.getDescription() : ""
                ));
            }
            System.out.println();
            TablePrinter.print(headers, rows);
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleUpdateDetails() {
        System.out.println("\n--- Update Details (press Enter to keep current value) ---");
        Customer c = loggedInCustomer;
        System.out.printf("First name [%s]: ", c.getFirstName());
        String fn = readLine(); if (fn.isBlank()) fn = c.getFirstName();
        System.out.printf("Last name  [%s]: ", c.getLastName());
        String ln = readLine(); if (ln.isBlank()) ln = c.getLastName();
        System.out.printf("Phone      [%s]: ", c.getPhone());
        String ph = readLine(); if (ph.isBlank()) ph = c.getPhone();
        System.out.printf("Address    [%s]: ", c.getAddress());
        String ad = readLine(); if (ad.isBlank()) ad = c.getAddress();

        try {
            loggedInCustomer = customerService.updateCustomer(
                    c.getCustomerId(), fn, ln, ph, ad);
            System.out.println("Details updated successfully.");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleChangePin() {
        System.out.println("\n--- Change PIN ---");
        System.out.print("Current PIN : "); String oldPin = readLine();
        System.out.print("New PIN     : "); String newPin = readLine();
        System.out.print("Confirm PIN : "); String confirm = readLine();

        if (!newPin.equals(confirm)) {
            printError("New PIN and confirmation do not match.");
            return;
        }
        try {
            customerService.changePin(loggedInCustomer.getCustomerId(), oldPin, newPin);
            System.out.println("PIN changed successfully.");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleLogout() {
        System.out.println("Goodbye, " + loggedInCustomer.getFullName() + "!");
        loggedInCustomer = null;
    }

    // ================================================================
    // Utility
    // ================================================================

    private String promptAccountNumber() {
        List<Account> accounts = accountService.getAccountsByCustomer(
                loggedInCustomer.getCustomerId());
        if (accounts.isEmpty()) {
            System.out.println("You have no accounts. Open one first.");
            return null;
        }
        System.out.println("Your accounts:");
        accounts.forEach(a -> System.out.printf("  %s (%s) — Balance: %.2f%n",
                a.getAccountNumber(), a.getAccountType().getDisplayName(), a.getBalance()));
        System.out.print("Account number: ");
        return readLine().toUpperCase();
    }

    private BigDecimal readAmount() {
        try {
            return new BigDecimal(readLine());
        } catch (NumberFormatException e) {
            printError("Invalid amount. Please enter a numeric value.");
            return null;
        }
    }

    private String readLine() {
        return scanner.nextLine().trim();
    }

    private void printError(String msg) {
        System.out.println("ERROR: " + msg);
    }

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║      JAVA BANKING MANAGEMENT SYSTEM      ║");
        System.out.println("║           Powered by JDBC + MySQL         ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void exitApp() {
        System.out.println("Thank you for using the Banking System. Goodbye!");
        try { com.banking.database.ConnectionPool.getInstance().shutdown(); }
        catch (Exception ignored) {}
        System.exit(0);
    }
}
