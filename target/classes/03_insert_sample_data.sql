-- Banking Management System
-- 03_insert_sample_data.sql
-- Run after 01_create_database.sql and 02_create_tables.sql.
-- Sample records use fixed IDs so the validation queries have predictable results.
-- Password values are placeholders, NOT usable password hashes.

USE banking_management;

-- The sample data script is intended for a fresh/empty database.
-- Do not rerun it against a database that already contains these IDs.

INSERT INTO users
    (user_id, full_name, email, mobile_number, password_hash, role, status)
VALUES
    (1, 'Admin User', 'admin@bank.com', '9000000001',
     'DEMO_HASH_ADMIN', 'ADMIN', 'ACTIVE'),
    (2, 'Rahul Sharma', 'rahul@gmail.com', '9000000002',
     'DEMO_HASH_RAHUL', 'CUSTOMER', 'ACTIVE'),
    (3, 'Priya Kumar', 'priya@gmail.com', '9000000003',
     'DEMO_HASH_PRIYA', 'CUSTOMER', 'ACTIVE');

-- Balances below are the final balances after the ledger transactions
-- inserted later in this file.
INSERT INTO accounts
    (account_id, user_id, account_number, account_type, balance, status)
VALUES
    (101, 2, '100000000001', 'SAVINGS', 5000.00, 'ACTIVE'),
    (102, 2, '100000000002', 'CURRENT', 0.00, 'ACTIVE'),
    (103, 3, '100000000003', 'SAVINGS', 8000.00, 'ACTIVE');

INSERT INTO bank_transactions
    (transaction_id, initiated_by, reference_number, transaction_type,
     amount, status, description, created_at, updated_at)
VALUES
    (1001, 2, 'TXN202612250001', 'DEPOSIT', 10000.00, 'SUCCESS',
     'Cash deposit', '2026-12-25 09:00:00', '2026-12-25 09:00:05'),
    (1002, 2, 'TXN202612250002', 'WITHDRAWAL', 2000.00, 'SUCCESS',
     'Cash withdrawal', '2026-12-25 10:00:00', '2026-12-25 10:00:05'),
    (1003, 2, 'TXN202612250003', 'TRANSFER', 3000.00, 'SUCCESS',
     'Transfer to Priya Kumar', '2026-12-25 11:00:00', '2026-12-25 11:00:05'),
    (1004, 3, 'TXN202612250004', 'DEPOSIT', 5000.00, 'SUCCESS',
     'Cash deposit', '2026-12-25 12:00:00', '2026-12-25 12:00:05');

-- A deposit is represented here by a CREDIT to the customer's account.
-- A withdrawal is represented by a DEBIT.
-- A transfer creates one DEBIT and one CREDIT entry for the same transaction.
INSERT INTO transaction_entries
    (entry_id, transaction_id, account_id, entry_type, amount, created_at)
VALUES
    (1, 1001, 101, 'CREDIT', 10000.00, '2026-12-25 09:00:05'),
    (2, 1002, 101, 'DEBIT',   2000.00, '2026-12-25 10:00:05'),
    (3, 1003, 101, 'DEBIT',   3000.00, '2026-12-25 11:00:05'),
    (4, 1003, 103, 'CREDIT',  3000.00, '2026-12-25 11:00:05'),
    (5, 1004, 103, 'CREDIT',  5000.00, '2026-12-25 12:00:05');

INSERT INTO transaction_audit
    (audit_id, transaction_id, changed_by, action, old_status, new_status,
     remarks, changed_at)
VALUES
    (1, 1001, 2, 'CREATED', NULL, 'PENDING',
     'Deposit transaction created', '2026-12-25 09:00:00'),
    (2, 1001, 1, 'STATUS_CHANGED', 'PENDING', 'SUCCESS',
     'Deposit completed', '2026-12-25 09:00:05'),
    (3, 1002, 2, 'CREATED', NULL, 'PENDING',
     'Withdrawal transaction created', '2026-12-25 10:00:00'),
    (4, 1002, 1, 'STATUS_CHANGED', 'PENDING', 'SUCCESS',
     'Withdrawal completed', '2026-12-25 10:00:05'),
    (5, 1003, 2, 'CREATED', NULL, 'PENDING',
     'Fund transfer initiated', '2026-12-25 11:00:00'),
    (6, 1003, 1, 'STATUS_CHANGED', 'PENDING', 'SUCCESS',
     'Fund transfer completed', '2026-12-25 11:00:05'),
    (7, 1004, 3, 'CREATED', NULL, 'PENDING',
     'Deposit transaction created', '2026-12-25 12:00:00'),
    (8, 1004, 1, 'STATUS_CHANGED', 'PENDING', 'SUCCESS',
     'Deposit completed', '2026-12-25 12:00:05');

-- Expected final balances:
-- Account 100000000001 (Rahul): 10000 - 2000 - 3000 = 5000
-- Account 100000000002 (Rahul): 0
-- Account 100000000003 (Priya): 3000 + 5000 = 8000
