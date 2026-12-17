# ACID in a bank transfer

| Property | What it protects | Example |
| --- | --- | --- |
| Atomicity | All changes in the transaction succeed or roll back as a unit. | If the credit fails after a debit of 50.00, the debit is undone. |
| Consistency | The transaction preserves the database rules and business invariants it enforces. | The conditional debit prevents a negative balance, and debiting and crediting the same amount preserves the combined total. |
| Isolation | Concurrent transactions interact according to the isolation level and locks. | A locking read makes the second client wait before calculating a new balance from the same account. |
| Durability | A committed change survives a crash under durable server settings. | After a successful commit, InnoDB can recover the completed transfer from its redo log with durable configuration. |

The exercise checks balances after each commit and rollback. Crash recovery is outside the lab.
