-- Run Step 1 only. Leave this transaction open while Session 2 runs Step 2.
-- Step 1
USE day22_bank;
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT balance INTO @locked_balance FROM accounts WHERE account_id = 1 FOR UPDATE;
SELECT CONNECTION_ID() AS session_id, @locked_balance AS locked_balance;
UPDATE accounts SET balance = @locked_balance - 100.00 WHERE account_id = 1;

-- Step 3
COMMIT;
