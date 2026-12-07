# Day 19: CRUD Operations

## Objective

Practice MySQL schema creation and the basic create, read, update, and delete operations with relational keys, safe filtering, joins, and transactions.

## Employee and Department Workshop

The separate `EmployeeDepartmentWorkshop` database has `departments` and `employees` tables. Employees have a required department FK; email and department name are unique; salary uses `DECIMAL(10,2)`; `phone_number` is optional. The seed file inserts **5 departments and 30 employees**, with varied roles, dates, salary amounts, A-initial names, and NULL phones.

`EmployeeDepartmentWorkshop/queries.sql` contains 12 explained queries covering all rows, BETWEEN, LIKE, IN, NULL, sorting, LIMIT, date filtering, substring matching, salary threshold, INNER JOIN, and LEFT JOIN. `TransactionPractice.sql` creates a session-local sandbox, then demonstrates a targeted UPDATE and DELETE in a committed transaction and a separate update that is rolled back without changing the workshop seed data.

## SportX Project Database

`ProjectDatabase/schema.sql` and `seed.sql` are a proposed MySQL mapping based on Day 18's Core Java ERD. They cover Sport, Tournament, Person and its role subtype tables, Team, Venue, Fixture, Match, ScoreEvent, and Standing. The seed creates at least 20 rows in each table (40 Teams, Players, ScoreEvents, and Standings; 80 Person records). Parent records are inserted before dependent records.

The Core Java application currently uses in-memory repositories; it is not connected to MySQL in this workspace. The schema follows the Day 18 assumptions, including role-specific home/away fixture FKs and an optional manager/team association. `organiser_id` remains a nullable scalar because no organiser entity exists in the Core Java source. TeamManager's reciprocal managed-team field is not stored; the schema uses one canonical optional unique FK from Team to TeamManager.

The top-level `schema.sql`, `seed.sql`, and `queries.sql` are the SportX main deliverables. Matching copies are provided under `ProjectDatabase/` to follow the requested folder structure; keep each pair synchronized if editing the SQL.

## MySQL execution order

These scripts target MySQL 8.0.16+ (recursive CTEs and enforced CHECK constraints). Run commands from the `Daily_Tasks/day19` directory in a MySQL client environment:

```powershell
mysql -u root -p --execute="source EmployeeDepartmentWorkshop/schema.sql"
mysql -u root -p --execute="source EmployeeDepartmentWorkshop/seed.sql"
mysql -u root -p --execute="source EmployeeDepartmentWorkshop/queries.sql"
mysql -u root -p --execute="source TransactionPractice.sql"
mysql -u root -p --execute="source ProjectDatabase/schema.sql"
mysql -u root -p --execute="source ProjectDatabase/seed.sql"
mysql -u root -p --execute="source ProjectDatabase/queries.sql"
```

Each schema script drops and recreates only its own tables in its named practice database. Run its seed script after the schema script on a clean setup; rerun schema first to reset the data. The SQL files require MySQL, not SQLite. No MySQL server/client was found in this development environment, so execution results are marked NOT RUN in `TestResults.md`; the scripts received a static review only.

## Files and conclusion

`SQLNotes.md` explains DDL/DML, types, filtering, safe writes, and transactions. The employee workshop stays separate from the project schema. This practice demonstrates how CRUD statements interact with keys and constraints to keep related rows consistent.
