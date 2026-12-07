# SQL Notes: CRUD and MySQL Basics

## DDL and DML

DDL (Data Definition Language) describes database structure. `CREATE TABLE employees (...)` defines a table. `DROP TABLE` removes its structure and data.

DML (Data Manipulation Language) works with rows:

```sql
INSERT INTO departments (department_name, location) VALUES ('Engineering', 'Bengaluru');
UPDATE employees SET salary = 70000.00 WHERE employee_id = 4;
DELETE FROM employees WHERE employee_id = 4;
SELECT employee_name, salary FROM employees WHERE salary > 60000;
```

`INSERT` adds rows, `UPDATE` changes matching rows, `DELETE` removes matching rows, and `SELECT` reads rows. Always inspect the `WHERE` condition: an UPDATE or DELETE without WHERE applies to every row.

## MySQL data types

- `INT`: whole-number identifiers and counts.
- `VARCHAR(n)`: variable-length text, such as a name or email.
- `DECIMAL(10,2)`: exact fixed-point values for salary and money. Binary floating-point types approximate many decimal fractions, so rounding can create incorrect money totals.
- `DATE`: a calendar date such as a hire date.
- `DATETIME`: a date and time such as a scheduled kickoff.
- `BOOLEAN`: true/false flag; MySQL represents it as a tiny integer (`0` or `1`).

## INSERT and related tables

Insert a parent before a child so its FK has a row to reference. The workshop inserts Department before Employee:

```sql
INSERT INTO departments (department_name, location)
VALUES ('Engineering', 'Bengaluru');
INSERT INTO employees (employee_name, email, salary, hire_date, department_id)
VALUES ('Aarav Menon', 'aarav@example.com', 92000.00, '2021-02-15', 1);
```

Multiple rows can be inserted in one statement with several parenthesized value groups, as in the seed scripts. Explicit column lists make scripts easier to maintain.

## UPDATE and DELETE safely

Use a key or another suitably selective predicate, then SELECT the affected row before committing. A broad condition can affect more rows than intended; omitting WHERE changes or removes every row. The transaction worksheet uses one employee ID at a time and demonstrates both COMMIT and ROLLBACK.

## SELECT and filtering

Examples use the `employees` table:

```sql
SELECT * FROM employees WHERE salary > 60000;                       -- WHERE filters
SELECT * FROM employees WHERE department_id IN (1, 3);              -- any listed value
SELECT * FROM employees WHERE salary BETWEEN 50000 AND 80000;       -- inclusive range
SELECT * FROM employees WHERE employee_name LIKE 'A%';              -- pattern (% means any length)
SELECT * FROM employees WHERE phone_number IS NULL;                 -- missing optional value
SELECT * FROM employees ORDER BY salary DESC, employee_id;          -- order rows
SELECT * FROM employees ORDER BY salary DESC LIMIT 5;               -- cap returned rows
```

Use `IS NULL` rather than `= NULL`. `BETWEEN` includes both endpoints. Add a tie-breaking column to ORDER BY when deterministic ordering matters.

## Transactions

`START TRANSACTION` begins a unit of work. `COMMIT` makes its changes permanent. `ROLLBACK` discards changes not yet committed. In the practice file, verification SELECTs occur before COMMIT; the separate rollback example checks the original value after rollback. MySQL transactions require a transactional engine such as InnoDB. These schemas target MySQL 8.0.16 or newer so CHECK constraints are enforced.
