-- Run Step 1 only, then wait for Session 2 to finish Step 2.
-- Step 1
USE day22_bank;
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT balance INTO @original_balance FROM accounts WHERE account_id = 1;
SELECT CONNECTION_ID() AS session_id, @original_balance AS original_balance;

-- Step 3
UPDATE accounts SET balance = @original_balance - 100.00 WHERE account_id = 1;
COMMIT;
SELECT balance AS balance_after_session_1 FROM accounts WHERE account_id = 1;
