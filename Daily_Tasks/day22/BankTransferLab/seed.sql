USE day22_bank;

-- Reset only the three lab accounts. Close any open lab transactions first.
INSERT INTO accounts (account_id, account_holder, balance)
VALUES (1, 'Aarav Menon', 1000.00),
       (2, 'Meera Iyer', 750.00),
       (3, 'Diya Kapoor', 500.00) AS sample
ON DUPLICATE KEY UPDATE account_holder = sample.account_holder, balance = sample.balance;
