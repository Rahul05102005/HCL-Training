# Day 22 – Transactions

Today I moved money between sample accounts, reproduced a lost update using two MySQL connections, and made SportX team registration atomic.

## What I practised

- Use commits, rollbacks, savepoints, and autocommit deliberately.
- Explain ACID through a transfer that must keep two balances in sync.
- Understand isolation levels and protect a read-modify-write operation with a row lock.

## Files

```text
day22/
├── README.md
├── TransactionNotes.md
├── ACIDProperties.md
├── IsolationLevels.md
├── transactions.sql
├── BankTransferLab/
│   ├── schema.sql
│   ├── seed.sql
│   └── bank-transfer.sql
├── ConcurrencyLab/
│   ├── lost-update-session1.sql
│   ├── lost-update-session2.sql
│   ├── row-lock-session1.sql
│   └── row-lock-session2.sql
├── ProjectTransaction/
│   ├── project-transaction.sql
│   └── TransactionExplanation.md
├── TestResults.md
└── CompletionChecklist.md
```

## Bank Transfer Lab

Use MySQL Workbench with MySQL 8.0.19 or newer and a scratch server with strict SQL mode. Open the files as SQL scripts and run each in order.

1. Run [schema.sql](BankTransferLab/schema.sql) to create the InnoDB accounts table.
2. Run [seed.sql](BankTransferLab/seed.sql) to set the three lab accounts to their starting balances. Run it again before repeating the transfer script.
3. Run [transactions.sql](transactions.sql) for a short exercise that ends with stock quantity 13.
4. Run [bank-transfer.sql](BankTransferLab/bank-transfer.sql) to see a successful transfer, a forced rollback, an insufficient-funds rejection, and a partial rollback with a savepoint. Read the result grids after each call.

## Concurrency Lab

Open the same server twice in Workbench using separate connection windows. The scripts print connection IDs so you can verify they are different. For each step, highlight only its statements and execute the selection. Running an entire file at once skips the intended handoff.

| Step | Lost update | Row-lock fix |
| --- | --- | --- |
| Reset | Run the bank seed on an idle connection. | Run the bank seed again after both lost-update sessions finish. |
| 1 | Run Step 1 in [lost-update-session1.sql](ConcurrencyLab/lost-update-session1.sql). | Run Step 1 in [row-lock-session1.sql](ConcurrencyLab/row-lock-session1.sql), leaving the transaction open. |
| 2 | Run Step 2 in [lost-update-session2.sql](ConcurrencyLab/lost-update-session2.sql). Both reads should show 1000.00. | Run Step 2 in [row-lock-session2.sql](ConcurrencyLab/row-lock-session2.sql). Its locking read waits while Session 1 holds the row lock. |
| 3 | Run Step 3 in Session 1. The balance becomes 900.00. | Commit in Session 1 using Step 3. Session 2's Step 2 should finish and show 900.00. |
| 4 | Run Step 4 in Session 2. Its stale calculation writes 950.00. | Run Step 4 in Session 2. Both deductions are reflected in the 850.00 balance. |

If a step errors or you stop the exercise, roll back any active transactions on both connections before resetting. Both clients should finish with a commit or rollback.

## SportX project transaction

1. On a scratch server, run the Day 19 [project schema](../day19/ProjectDatabase/schema.sql) and [seed](../day19/ProjectDatabase/seed.sql). The schema resets the Day 19 practice tables.
2. Apply the Day 21 [project CHECK](../day21/ProjectDatabase/constraints.sql) by selecting only the opening database selection and ALTER statement. Run the Day 21 [project indexes](../day21/ProjectDatabase/indexes.sql).
3. Run [project-transaction.sql](ProjectTransaction/project-transaction.sql). One registration commits with a standing. A second registration fails on its standing insert and the team insert rolls back. Rebuild the scratch schema and seed before repeating this demonstration.

See the [transaction notes](TransactionNotes.md), [ACID examples](ACIDProperties.md), [isolation comparison](IsolationLevels.md), and [SportX explanation](ProjectTransaction/TransactionExplanation.md). The [test results](TestResults.md) record the observed outcomes.
