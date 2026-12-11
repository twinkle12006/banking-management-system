-- =============================================================
-- Banking Management System — Database Schema
-- MySQL 8
-- =============================================================

CREATE DATABASE IF NOT EXISTS banking_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE banking_db;

-- -------------------------------------------------------------
-- customers
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT          NOT NULL AUTO_INCREMENT,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    phone       VARCHAR(30)  NOT NULL,
    address     VARCHAR(500),
    pin_hash    VARCHAR(255) NOT NULL,       -- BCrypt hash, never plain text
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_customers       PRIMARY KEY (customer_id),
    CONSTRAINT uq_customers_email UNIQUE      (email),

    INDEX idx_customers_email (email)
);

-- -------------------------------------------------------------
-- accounts
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS accounts (
    account_id     INT            NOT NULL AUTO_INCREMENT,
    account_number VARCHAR(20)    NOT NULL,
    customer_id    INT            NOT NULL,
    account_type   ENUM('SAVINGS','CURRENT') NOT NULL,
    balance        DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    active         BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_accounts              PRIMARY KEY (account_id),
    CONSTRAINT uq_accounts_number       UNIQUE      (account_number),
    CONSTRAINT fk_accounts_customer     FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE CASCADE,

    -- Prevent duplicate active account types per customer
    CONSTRAINT uq_active_account_type
        UNIQUE (customer_id, account_type, active),

    INDEX idx_accounts_customer (customer_id),
    INDEX idx_accounts_number   (account_number)
);

-- -------------------------------------------------------------
-- transactions
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id         INT            NOT NULL AUTO_INCREMENT,
    account_id             INT            NOT NULL,
    transaction_type       ENUM('DEPOSIT','WITHDRAWAL','TRANSFER_OUT','TRANSFER_IN') NOT NULL,
    amount                 DECIMAL(15, 2) NOT NULL,
    balance_after          DECIMAL(15, 2) NOT NULL,
    description            VARCHAR(255),
    related_account_number VARCHAR(20),   -- populated for transfers
    transaction_date       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_transactions          PRIMARY KEY (transaction_id),
    CONSTRAINT fk_transactions_account  FOREIGN KEY (account_id)
        REFERENCES accounts(account_id)
        ON DELETE CASCADE,
    CONSTRAINT chk_amount_positive      CHECK (amount > 0),

    INDEX idx_transactions_account  (account_id),
    INDEX idx_transactions_date     (transaction_date)
);
