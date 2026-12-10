# Online Course Enrollment and Analytics Management System

Use MySQL 8.0.16 or later in the MySQL 8.0 series for enforced CHECK constraints. Open a MySQL client from this directory with an account that can create a database, tables, views, and indexes.

```text
mysql -u root -p
```

At the MySQL prompt, run the scripts in order against a fresh database. Run the setup, seed, and query scripts once per fresh database because they create tables, insert fixed IDs, and create an index.

```sql
SOURCE schema.sql;
SOURCE insert_data.sql;
SOURCE queries.sql;
SOURCE transaction.sql;
```

The seed data has 10 students, 5 courses, 15 enrollments, and 15 payment rows. Each student can enroll in a course once, and each enrollment can have up to one payment row. A pending payment records zero collected and has no payment date.

The first 11 examples cover WHERE, BETWEEN, INNER JOIN, LEFT JOIN, GROUP BY, COUNT, HAVING, SUM, a view, an index, and unpaid enrollment identification. The initial unpaid report returns enrollments 3, 8, and 13. It also includes enrollments without payment rows when present. Example 12 uses a scalar subquery to find courses priced above the catalog average of 1620.00. It returns Data Analytics and Web Development.

The scripts demonstrate all four CRUD operations. The seed script creates rows with `INSERT`, the query script reads them with `SELECT`, and the transaction script demonstrates `UPDATE` and `DELETE`.

The transaction script commits payment for enrollment 3. It temporarily records payment for enrollment 8, then rolls it back. The final example deletes the pending payment row for enrollment 8 and rolls back that deletion. Its row count goes from 0 after the deletion to 1 after the rollback.

### How the demo relates to ACID

- **Atomicity.** The payment status, amount, and date change together. Rolling back enrollment 8 restores all three values.
- **Consistency.** Foreign keys require a payment to reference an existing enrollment. The payment check constraint requires a paid row to have a positive amount and a payment date.
- **Isolation.** Under InnoDB's default `REPEATABLE READ` level, a plain `SELECT` in a second session cannot see the uncommitted payment change or deletion. The demo's own session can see its changes before rollback.
- **Durability.** The payment for enrollment 3 remains saved after `COMMIT` and is visible after reconnecting. InnoDB uses its redo log for crash recovery. This demo verifies persistence across connections.
