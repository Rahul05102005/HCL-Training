# Isolation levels in MySQL/InnoDB

- **Dirty read** means reading a change another transaction has yet to commit and might roll back.
- **Non-repeatable read** means rereading the same row in one transaction and seeing a newer committed value.
- **Phantom read** means rerunning a range query and seeing a different set of matching rows.
- **Lost update** means a later write based on a stale value overwrites an earlier update.

| Isolation level | Dirty read | Non-repeatable read | Phantom read | Lost update with a plain read and later absolute write |
| --- | --- | --- | --- | --- |
| READ UNCOMMITTED | Possible | Possible | Possible | Possible |
| READ COMMITTED | Prevented | Possible | Possible | Possible. This is the level used in the lab. |
| REPEATABLE READ | Prevented | Prevented for consistent reads | Prevented for repeated consistent reads | Possible with stale calculations. Snapshot reads do not lock a row. |
| SERIALIZABLE | Prevented | Prevented | Prevented | In an explicit transaction, shared read locks block conflicting writes or cause a deadlock that requires retry. |

At READ COMMITTED, each plain SELECT gets a new snapshot. InnoDB's default REPEATABLE READ uses the first consistent snapshot for later plain reads within the transaction. A locking read uses current data and can behave differently from a plain snapshot read. At REPEATABLE READ, indexed range locking reads can take next-key locks that also protect gaps. The table describes repeated reads of other transactions' changes. Your own writes can still change what you see. [MySQL isolation levels](https://dev.mysql.com/doc/refman/8.0/en/innodb-transaction-isolation-levels.html)

In the lab, both clients read 1000.00. Session 1 writes 900.00 and commits. Session 2 then writes its precomputed 950.00, losing Session 1's deduction. With `SELECT ... FOR UPDATE`, Session 2 waits, reads 900.00 after the first commit, and writes 850.00. For a simple deduction, a single statement using `SET balance = balance - amount` with a funds check also avoids the stale read. [MySQL locking reads](https://dev.mysql.com/doc/refman/8.0/en/innodb-locking-reads.html)
