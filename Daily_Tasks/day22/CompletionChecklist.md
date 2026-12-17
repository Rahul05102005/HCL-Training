# Day 22 completion checklist

- [x] Reviewed Day 19 transactions and SportX schema, Day 20 reports, Day 21 constraints and indexes, and the SportX registration flow.
- [x] Added the requested Day 22 files and documented the MySQL Workbench execution order.
- [x] Explained transactions, autocommit, START TRANSACTION, COMMIT, ROLLBACK, SAVEPOINT, and ROLLBACK TO SAVEPOINT.
- [x] Ran the transaction fundamentals script and confirmed its final quantity.
- [x] Explained all four ACID properties through the bank transfer.
- [x] Documented the four isolation levels and compared dirty reads, non-repeatable reads, phantoms, and lost updates.
- [x] Created an InnoDB accounts table with DECIMAL balances, keys, validation, and three resettable sample accounts.
- [x] Verified a successful transfer, forced rollback, insufficient funds, and partial rollback followed by commit.
- [x] Reproduced a lost update using two distinct MySQL connections.
- [x] Verified a real row-lock wait and confirmed both deductions were reflected after using SELECT FOR UPDATE.
- [x] Used the existing SportX tournament, team, and standing tables for atomic registration.
- [x] Verified the SportX commit and forced the second write to fail, confirming the earlier insert rolled back.
- [x] Documented SportX's in-memory application storage and the lock protocol for proposed MySQL writers.
- [x] Recorded observed results and left Day 22 unstaged for review.
