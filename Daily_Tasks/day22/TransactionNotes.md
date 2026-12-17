# Transaction basics

A transaction groups changes into one unit of work. A bank transfer uses two updates because the money leaving one account needs to arrive in the other.

| SQL | What it does | Example |
| --- | --- | --- |
| `START TRANSACTION` | Begin an explicit transaction. | Start before debiting the sender. |
| `COMMIT` | Keep all pending changes and release transaction locks. | Commit after the debit and credit each affect one row. |
| `ROLLBACK` | Undo pending changes and end the transaction. | Restore the debit after a failure before the credit. |
| `SAVEPOINT completed_transfer` | Name a point inside an open transaction. | Mark the point after the first debit and credit. |
| `ROLLBACK TO SAVEPOINT completed_transfer` | Undo changes made after the marker and keep the transaction open. | Discard a second transfer, then commit the first. |

With `autocommit = 1`, each successful standalone statement commits unless it is inside an explicit transaction. With `autocommit = 0`, statements against InnoDB can open a transaction implicitly. Finish it with a commit or rollback. Switching autocommit from 0 to 1 commits pending work, so resolve the transaction first.

`transactions.sql` inserts a quantity of 10 under autocommit, commits an increase to 12, rolls back a change to 20, and finally keeps an increase to 13 while discarding a later change to 99. DDL such as creating or dropping a stored procedure can implicitly commit, so procedure setup and cleanup sit outside the lab transactions. Use idle connections when starting the labs.
