# Transaction Report

## Safety

The transaction examples in `../sql/student_database.sql` use a temporary InnoDB table named `transaction_demo`. It is separate from `Student`, `Course`, and `Enrollment`, so the examples cannot alter the assignment's sample records. The temporary table is dropped at the end of the script and is also cleared before it is created again in the same session.

## Scenario 1: COMMIT

The script starts a transaction, inserts `demo_id = 1`, and commits. The following SELECT checks for that row. A commit finishes the transaction and keeps its change.

## Scenario 2: ROLLBACK

The script starts another transaction, inserts `demo_id = 2`, selects it before the rollback, and then rolls the transaction back. The final SELECT checks the same ID after rollback. The insert is expected to be absent because rollback cancels changes made in that transaction.

## Actual execution status

MySQL 8 is installed and running, but the local root connection requires a password. The passwordless connection check was denied, so neither transaction scenario was run against a database in this session. The behavior above describes what the SQL is intended to demonstrate; it is not presented as observed query output. `../output/QUERY_OUTPUT.md` explains how to run the script and save actual results after authenticating locally.
