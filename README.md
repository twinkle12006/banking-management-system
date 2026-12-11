# Java Banking Management System

A fully functional **Banking Management System** built with **Java 17**, **JDBC**, and **MySQL 8**. It demonstrates core Java, OOP, SQL, and database transaction skills without any framework magic — no Spring Boot, no Hibernate, no ORM.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Problem Statement](#2-problem-statement)
3. [Features](#3-features)
4. [Technology Stack](#4-technology-stack)
5. [Architecture](#5-architecture)
6. [Database Schema](#6-database-schema)
7. [ER Diagram](#7-er-diagram)
8. [Setup Instructions](#8-setup-instructions)
9. [MySQL Configuration](#9-mysql-configuration)
10. [Running the Application](#10-running-the-application)
11. [Running the Tests](#11-running-the-tests)
12. [Sample Console Output](#12-sample-console-output)
13. [Key Java & JDBC Concepts Used](#13-key-java--jdbc-concepts-used)
14. [Future Enhancements](#14-future-enhancements)

---

## 1. Project Overview

This project simulates the back-end of a retail bank. Customers can open savings and current accounts, deposit and withdraw money, transfer funds between accounts, and view their transaction history. Every money-movement operation is wrapped in an explicit JDBC transaction with proper `commit` / `rollback` handling.

---

## 2. Problem Statement

Traditional banking applications tightly couple their business logic to a specific framework, making it hard to understand what is actually happening at the database level. This project strips away those abstractions to show:

- how JDBC connects to a relational database
- how SQL transactions guarantee atomicity
- how layered architecture separates concerns
- how BCrypt prevents credential theft even if the database is compromised

---

## 3. Features

| Category | Feature |
|---|---|
| Customer Management | Register, login (BCrypt PIN), update details, change PIN |
| Account Management | Open savings / current accounts, view balance, close account |
| Banking Operations | Deposit, withdrawal, fund transfer |
| Safety | Insufficient-balance check, invalid-amount check, same-account transfer block |
| Concurrency | `SELECT … FOR UPDATE` row locking prevents race conditions |
| Transaction History | Full ledger per account with timestamps |
| Security | BCrypt-hashed PINs, `PreparedStatement` throughout (no SQL injection), credentials in `application.properties` (gitignored) |

---

## 4. Technology Stack

| Tool | Version | Purpose |
|---|---|---|
| Java | 17 | Core language |
| MySQL | 8 | Relational database |
| JDBC | (JDK built-in) | Database connectivity |
| mysql-connector-j | 8.3.0 | MySQL JDBC driver |
| jBCrypt | 0.4 | Password hashing |
| Maven | 3.9+ | Build and dependency management |
| JUnit 5 | 5.10.1 | Unit testing |
| Mockito | 5.8.0 | Mocking for unit tests |

---

## 5. Architecture

```
src/main/java/com/banking/
├── model/          Plain Java objects (Customer, Account, Transaction, enums)
├── dao/            Database access interfaces + JDBC implementations
├── service/        Business logic interfaces + implementations
├── database/       Connection pool + config loader
├── exception/      Custom checked exceptions
├── util/           Validation, password hashing, table formatting
└── ui/             Console menu (BankingApp entry point)
```

### Layer responsibilities

**`model`** — Pure data holders. No logic, no database access. Enums (`AccountType`, `TransactionType`) live here.

**`dao`** — One interface + one implementation per entity. The interface declares *what* operations exist; the implementation uses JDBC to perform them. This separation means tests can inject a mock DAO without touching a real database.

**`service`** — Enforces business rules (validate amounts, check balances, prevent duplicates) and orchestrates multiple DAO calls within a single JDBC transaction. Services depend on DAO *interfaces*, not implementations (Dependency Inversion).

**`database`** — `DatabaseConfig` reads credentials from `application.properties`. `ConnectionPool` maintains a pool of re-usable JDBC connections and always resets `autoCommit=true` on release, preventing accidental transaction leaks.

**`exception`** — Typed exceptions (`InsufficientFundsException`, `AccountNotFoundException`, etc.) let callers handle specific failure modes cleanly instead of inspecting generic error messages.

**`util`** — `PasswordUtil` wraps BCrypt. `InputValidator` centralises all format/range checks. `TablePrinter` formats console output.

**`ui`** — `ConsoleMenu` handles all user I/O. It calls services and formats results; it never talks to the database directly.

---

## 6. Database Schema

```sql
customers
  customer_id  INT PK AUTO_INCREMENT
  first_name   VARCHAR(100)
  last_name    VARCHAR(100)
  email        VARCHAR(255) UNIQUE
  phone        VARCHAR(30)
  address      VARCHAR(500)
  pin_hash     VARCHAR(255)   -- BCrypt hash
  created_at   DATETIME

accounts
  account_id     INT PK AUTO_INCREMENT
  account_number VARCHAR(20) UNIQUE       -- e.g. ACC0000001
  customer_id    INT FK → customers
  account_type   ENUM('SAVINGS','CURRENT')
  balance        DECIMAL(15,2)
  active         BOOLEAN
  created_at     DATETIME
  UNIQUE(customer_id, account_type, active)  -- one active account per type per customer

transactions
  transaction_id         INT PK AUTO_INCREMENT
  account_id             INT FK → accounts
  transaction_type       ENUM('DEPOSIT','WITHDRAWAL','TRANSFER_OUT','TRANSFER_IN')
  amount                 DECIMAL(15,2)  CHECK > 0
  balance_after          DECIMAL(15,2)
  description            VARCHAR(255)
  related_account_number VARCHAR(20)    -- for transfers
  transaction_date       DATETIME
```

---

## 7. ER Diagram

```mermaid
erDiagram
    CUSTOMERS {
        int customer_id PK
        string first_name
        string last_name
        string email
        string phone
        string address
        string pin_hash
        datetime created_at
    }

    ACCOUNTS {
        int account_id PK
        string account_number
        int customer_id FK
        enum account_type
        decimal balance
        boolean active
        datetime created_at
    }

    TRANSACTIONS {
        int transaction_id PK
        int account_id FK
        enum transaction_type
        decimal amount
        decimal balance_after
        string description
        string related_account_number
        datetime transaction_date
    }

    CUSTOMERS ||--o{ ACCOUNTS : "owns"
    ACCOUNTS  ||--o{ TRANSACTIONS : "has"
```

---

## 8. Setup Instructions

### Prerequisites

| Requirement | Minimum version |
|---|---|
| Java JDK | 17 |
| Apache Maven | 3.9 |
| MySQL Server | 8.0 |

### Step 1 — Clone the repository

```bash
git clone https://github.com/your-username/banking-system.git
cd banking-system
```

### Step 2 — Configure the database credentials

```bash
# Linux / macOS
cp src/main/resources/application.properties.example \
   src/main/resources/application.properties

# Windows (PowerShell)
Copy-Item src\main\resources\application.properties.example `
          src\main\resources\application.properties
```

Open `src/main/resources/application.properties` and set your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/banking_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=your_actual_password
db.pool.size=10
```

### Step 3 — Create the database schema

```bash
mysql -u root -p < sql/schema.sql
```

### Step 4 — (Optional) Load sample data

```bash
mysql -u root -p < sql/sample_data.sql
```

Sample customers all use PIN `1234`.

---

## 9. MySQL Configuration

The connection URL parameters explained:

| Parameter | Why |
|---|---|
| `useSSL=false` | Disables SSL for local development (enable in production) |
| `serverTimezone=UTC` | Avoids timezone mismatch errors with MySQL 8 |
| `allowPublicKeyRetrieval=true` | Required by MySQL 8 when connecting without SSL |

If your MySQL user is not `root`, create a dedicated user:

```sql
CREATE USER 'banking_user'@'localhost' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON banking_db.* TO 'banking_user'@'localhost';
FLUSH PRIVILEGES;
```

---

## 10. Running the Application

```bash
# Build and package
mvn package -DskipTests

# Run
java -jar target/banking-system-1.0.0.jar
```

Or to compile and run directly without packaging:

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.banking.ui.BankingApp"
```

---

## 11. Running the Tests

```bash
# Run all tests (no database required — Mockito stubs replace it)
mvn test

# Run a single test class
mvn test -Dtest=TransactionServiceTest

# Run with verbose output
mvn test -Dtest=TransactionServiceTest -pl . --no-transfer-progress
```

### Test coverage overview

| Test class | What it covers |
|---|---|
| `CustomerServiceTest` | Registration validation, duplicate email, login, wrong PIN |
| `AccountServiceTest` | Account creation, duplicate account type, negative deposit, missing customer |
| `TransactionServiceTest` | Deposit, withdrawal, insufficient funds, transfer atomicity, rollback |
| `InputValidatorTest` | Amount, email, PIN validation rules |

---

## 12. Sample Console Output

```
╔══════════════════════════════════════════╗
║      JAVA BANKING MANAGEMENT SYSTEM      ║
║           Powered by JDBC + MySQL         ║
╚══════════════════════════════════════════╝

╔═══════════════════════════════╗
║         MAIN MENU             ║
╠═══════════════════════════════╣
║  1. Register new customer     ║
║  2. Login                     ║
║  0. Exit                      ║
╚═══════════════════════════════╝
Select option: 2

--- Login ---
Email : alice@example.com
PIN   : 1234
Login successful. Welcome, Alice Smith!

╔══════════════════════════════════════╗
║  Welcome, Alice                      ║
╠══════════════════════════════════════╣
...
Select option: 4

--- Deposit ---
Your accounts:
  ACC0000001 (Savings Account) — Balance: 4500.00
  ACC0000002 (Current Account) — Balance: 2500.00
Account number: ACC0000001
Amount: 500.00
Deposit successful.  New balance: 5000.00
```

---

## 13. Key Java & JDBC Concepts Used

### Java Core

| Concept | Where used | Interview explanation |
|---|---|---|
| **Encapsulation** | All model classes | Private fields with public getters/setters hide internal state |
| **Interfaces** | `CustomerDao`, `CustomerService`, etc. | Decouple callers from implementations; enable mock injection in tests |
| **Enums** | `AccountType`, `TransactionType` | Type-safe constants that prevent invalid string values reaching the DB |
| **Generics** | `Optional<Customer>`, `List<Account>` | Type-safe collections without casting |
| **Java Streams** | `AccountServiceImpl.getAccountSummary` | Filter active accounts, sum balances, build a formatted string |
| **BigDecimal** | All monetary fields | Exact decimal arithmetic; `double` and `float` have rounding errors |
| **Custom Exceptions** | `InsufficientFundsException`, etc. | Carry domain-specific context (e.g. current balance and requested amount) |
| **Functional Interface** | `ParamSetter` in `TransactionDaoImpl` | Removes boilerplate by passing parameter-binding logic as a lambda |
| **Singleton pattern** | `ConnectionPool` | One pool shared across the entire application |
| **AtomicInteger** | `AccountNumberGenerator` | Thread-safe counter without synchronised blocks |

### JDBC

| Concept | Where used |
|---|---|
| `PreparedStatement` | Every SQL statement that takes user input — prevents SQL injection |
| `setAutoCommit(false)` | `deposit`, `withdraw`, `transfer` in `TransactionServiceImpl` |
| `commit()` | Called after all statements in a transaction succeed |
| `rollback()` | Called in every `catch` block that catches a mid-transaction failure |
| `SELECT … FOR UPDATE` | `findAndLock()` — row-level lock prevents concurrent balance corruption |
| `RETURN_GENERATED_KEYS` | `save()` methods — retrieves the auto-generated primary key |
| Connection pooling | `ConnectionPool` — avoids the cost of opening a new TCP connection per request |

### SQL

| Concept | Where used |
|---|---|
| Primary + foreign keys | Schema integrity; cascading deletes |
| `UNIQUE` constraints | `email`, `account_number`, prevents duplicate active account types |
| `CHECK` constraint | `amount > 0` on the transactions table |
| `DECIMAL(15,2)` | Exact monetary storage |
| `ENUM` | `account_type`, `transaction_type` — restricts column to known values |
| `JOIN` | Transaction queries join `accounts` to retrieve `account_number` |
| Aggregate query | `MAX(CAST(SUBSTRING(account_number,4) AS UNSIGNED))` seeds the account generator |
| Indexes | On `email`, `account_number`, `customer_id`, `transaction_date` |

---

## 14. Future Enhancements

- **Swing GUI** — Replace the console menu with a Swing `JFrame` interface.
- **Interest calculation** — Scheduled job to apply monthly interest to savings accounts.
- **Account statements** — Generate PDF statements using Apache PDFBox.
- **Audit log** — Immutable log table for all administrative actions.
- **Multi-currency** — Store an `ISO 4217` currency code per account.
- **Integration tests** — Use an in-memory H2 database or Testcontainers to test DAOs against a real SQL engine.
- **Connection pool library** — Replace the hand-rolled pool with HikariCP for production use.
