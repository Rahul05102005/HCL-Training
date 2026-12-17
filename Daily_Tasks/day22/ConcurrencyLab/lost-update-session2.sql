-- Run Step 2 after Session 1 reads. Wait for Step 3 to commit before Step 4.
-- Step 2
USE day22_bank;
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT balance INTO @original_balance FROM accounts WHERE account_id = 1;
SELECT CONNECTION_ID() AS session_id, @original_balance AS original_balance;

-- Step 4
UPDATE accounts SET balance = @original_balance - 50.00 WHERE account_id = 1;
COMMIT;
SELECT balance AS final_balance_after_stale_write FROM accounts WHERE account_id = 1;
