CREATE DATABASE IF NOT EXISTS campus_atm_db;
USE campus_atm_db;

DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_transaction_type
        CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL')),
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- Demo PINs: 1234 and 5678
INSERT INTO accounts
    (account_number, customer_name, pin_hash, balance)
VALUES
    ('1000000001', 'Alex Student',
     '03AC674216F3E15C761EE1A5E255F067953623C8B388B4459E13F978D7C4F98',
     500.00),
    ('1000000002', 'Taylor Campus',
     'D6AD4D7FF174CB8FB8EBF3D6F5A9EE9E6B85FE48D74D55D2EB6D5AF8D3C5FEA',
     250.00);
