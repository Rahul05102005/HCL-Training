-- This session-local table isolates the exercise from the employee seed dataset.
CREATE TEMPORARY TABLE transaction_employee_sandbox (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL
) ENGINE = InnoDB;
INSERT INTO transaction_employee_sandbox VALUES
(1, 'Aarav Menon', 92000.00),
(2, 'Ananya Rao', 88500.00),
(3, 'Aditya Shah', 76000.00);

-- This transaction is an intentional practice example. Inspect the two targeted rows before COMMIT.
START TRANSACTION;
UPDATE transaction_employee_sandbox
SET salary = salary + 1000.00
WHERE employee_id = 1;
SELECT employee_id, employee_name, salary
FROM transaction_employee_sandbox
WHERE employee_id = 1;

DELETE FROM transaction_employee_sandbox
WHERE employee_id = 3;
SELECT employee_id, employee_name
FROM transaction_employee_sandbox
WHERE employee_id = 3;
-- Expected: the UPDATE is visible; the DELETE verification returns no row.
COMMIT;

-- Separate rollback demonstration: the salary change is undone and is not kept.
START TRANSACTION;
UPDATE transaction_employee_sandbox
SET salary = salary + 500.00
WHERE employee_id = 2;
SELECT employee_id, employee_name, salary
FROM transaction_employee_sandbox
WHERE employee_id = 2;
ROLLBACK;
SELECT employee_id, employee_name, salary
FROM transaction_employee_sandbox
WHERE employee_id = 2;
-- Expected: after ROLLBACK, employee 2 has the original salary again.

-- COMMIT makes the transaction's changes permanent. ROLLBACK cancels uncommitted changes.
-- Every UPDATE and DELETE above is constrained by a primary-key WHERE condition.
