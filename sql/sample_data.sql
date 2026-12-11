-- =============================================================
-- Banking Management System — Sample Data
-- Run schema.sql first.
-- =============================================================

USE banking_db;

-- -------------------------------------------------------------
-- Customers
-- PIN for all sample customers is: 1234
-- Hash generated with BCrypt work factor 12.
-- DO NOT use these hashes in production — generate fresh ones.
-- -------------------------------------------------------------
INSERT INTO customers (first_name, last_name, email, phone, address, pin_hash) VALUES
('Alice',   'Smith',   'alice@example.com',   '+44 7700 900001', '10 High Street, London',       '$2a$12$KIx8K9i1P2Z7Qh3mN4vBuOj5LQ0wFY8aT1cRdE6nMpSqVgW2XzYOG'),
('Bob',     'Johnson', 'bob@example.com',     '+44 7700 900002', '22 Oak Avenue, Manchester',    '$2a$12$KIx8K9i1P2Z7Qh3mN4vBuOj5LQ0wFY8aT1cRdE6nMpSqVgW2XzYOG'),
('Carol',   'Williams','carol@example.com',   '+44 7700 900003', '5 Elm Road, Birmingham',       '$2a$12$KIx8K9i1P2Z7Qh3mN4vBuOj5LQ0wFY8aT1cRdE6nMpSqVgW2XzYOG');

-- -------------------------------------------------------------
-- Accounts
-- -------------------------------------------------------------
INSERT INTO accounts (account_number, customer_id, account_type, balance) VALUES
('ACC0000001', 1, 'SAVINGS', 5000.00),
('ACC0000002', 1, 'CURRENT', 2500.00),
('ACC0000003', 2, 'SAVINGS', 10000.00),
('ACC0000004', 3, 'CURRENT',  750.00);

-- -------------------------------------------------------------
-- Transactions  (historical — recorded after the accounts above)
-- -------------------------------------------------------------
INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description) VALUES
(1, 'DEPOSIT',    5000.00, 5000.00, 'Initial deposit'),
(2, 'DEPOSIT',    2500.00, 2500.00, 'Initial deposit'),
(3, 'DEPOSIT',   10000.00,10000.00, 'Initial deposit'),
(4, 'DEPOSIT',     750.00,  750.00, 'Initial deposit'),
(1, 'WITHDRAWAL', 1000.00, 4000.00, 'ATM withdrawal'),
(3, 'TRANSFER_OUT', 500.00, 9500.00, 'Transfer to ACC0000001'),
(1, 'TRANSFER_IN',  500.00, 4500.00, 'Transfer from ACC0000003');

-- After the transfers above the correct balances are:
UPDATE accounts SET balance = 4500.00 WHERE account_number = 'ACC0000001';
UPDATE accounts SET balance = 9500.00 WHERE account_number = 'ACC0000003';
