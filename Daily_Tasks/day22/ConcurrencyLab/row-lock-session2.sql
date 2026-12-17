-- Run Step 2 while Session 1 holds the lock. It will resume after Step 3.
-- Step 2
USE day22_bank;
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SET @locked_balance = NULL;
SELECT CONNECTION_ID() AS session_id;
SELECT balance INTO @locked_balance FROM accounts WHERE account_id = 1 FOR UPDATE;
SELECT @locked_balance AS balance_after_wait;

-- Step 4
-- Run only after Step 2 returns 900.00.
UPDATE accounts SET balance = @locked_balance - 50.00
WHERE account_id = 1 AND @locked_balance = 900.00;
COMMIT;
SELECT balance AS final_balance_after_both_updates FROM accounts WHERE account_id = 1;
