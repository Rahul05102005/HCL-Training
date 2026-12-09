# Day 21 – Views, Indexing & Constraints

Today I used the Day 20 shop database to check what happens when bad data reaches MySQL, compare query plans, and build an order report. I applied the same ideas to the Day 19 SportX database design.

## What I practised

- Keep records consistent using keys, required fields, checks, and defaults.
- Decide what should happen to child rows when a parent is deleted.
- Compare B-tree index plans with `EXPLAIN`.
- Use views to simplify reports and control which columns a reporting account can read.

## Files and execution order

Open the files in MySQL Workbench and use a scratch MySQL 8.0.16 or newer connection with strict SQL mode enabled. The earlier schema files rebuild their tables, so use a practice instance that has no data you need to keep.

### E-commerce

1. Run Day 20's [schema](../day20/ECommerceWorkshop/schema.sql) and [seed data](../day20/ECommerceWorkshop/seed.sql).
2. Run [constraints.sql](constraints.sql) once. In [ConstraintTesting.sql](ConstraintTesting.sql), run the setup and each numbered statement in the same connection. Continue after each expected error and run through the final rollback.
3. Run [IndexPerformance.sql](IndexPerformance.sql), then [indexes.sql](indexes.sql) once, then [IndexPerformance.sql](IndexPerformance.sql) again.
4. Run [views.sql](views.sql) and [ViewTesting.sql](ViewTesting.sql).

### SportX proposed database

1. Run Day 19's [project schema](../day19/ProjectDatabase/schema.sql) and [seed data](../day19/ProjectDatabase/seed.sql).
2. Run [ProjectDatabase/constraints.sql](ProjectDatabase/constraints.sql) once. Continue after the expected check error and execute the rollback in the same connection.
3. Run [ProjectDatabase/indexes.sql](ProjectDatabase/indexes.sql) and [ProjectDatabase/views.sql](ProjectDatabase/views.sql). The view file ends with a sample schedule query.

The shop report shows order totals at the original sale prices. The SportX report combines the schedule with referee assignments and any recorded scores. SportX Core Java still uses in-memory repositories.

The [constraint notes](ConstraintsNotes.md), [indexing notes](IndexingNotes.md), and [view notes](ViewsNotes.md) explain the choices. The [test results](TestResults.md) and [checklist](CompletionChecklist.md) record what was verified.
