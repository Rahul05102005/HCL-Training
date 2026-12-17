# Day 22 test results

Executed on an isolated MySQL Community Server 8.0.43 instance with InnoDB. SportX used the Day 19 schema and seed with the Day 21 standings check and project indexes applied.

| Exercise | Observed result | Status |
| --- | --- | --- |
| Fundamentals | The autocommit, commit, rollback, and savepoint example returned a final stock quantity of 13. | PASS |
| Bank transfer | Sending 100.00 from account 1 to account 2 changed their balances from 1000.00 and 750.00 to 900.00 and 850.00. | PASS |
| Forced bank rollback | Account 1 showed 850.00 after its uncommitted debit. Error 1644 triggered rollback, restoring it to 900.00. Account 2 stayed at 850.00. | PASS |
| Insufficient balance | The attempted 9999.00 transfer returned error 1644. Accounts 1 and 2 remained at 900.00 and 850.00. | PASS |
| Savepoint | After the extra transfer, accounts 2 and 3 showed 800.00 and 550.00. Rolling back to the savepoint and committing produced 810.00 and 540.00. The total across all three accounts was 2250.00. | PASS |
| Lost update | Connections 17 and 18 each read 1000.00. Session 1 committed 900.00. Session 2's stale calculation overwrote it with 950.00. | PASS |
| Row-lock fix | MySQL reported connection 29 waiting for connection 30 on the accounts PRIMARY index in `sys.innodb_lock_waits`. After the blocker committed, the waiting read returned 900.00. Its update brought the balance to 850.00, confirmed from a separate connection. | PASS |
| SportX registration | Tournament 1 initially had teams 1 and 2. Team 22001 and standing 22001 committed together, with zero matches played and zero points for the new team. | PASS |
| SportX rollback | The second registration failed during the standing insert with error 1062 on `standing.PRIMARY`. Team 22002 and its standing both had zero rows afterward, and team 22001 remained registered. | PASS |

Crash-recovery testing and hands-on reproduction of every isolation-level anomaly were **NOT RUN**. The two executed concurrency scenarios both used READ COMMITTED.
