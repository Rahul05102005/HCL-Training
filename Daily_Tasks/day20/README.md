# Day 20: Joins and Aggregations

## Objective

Learn how SQL combines related rows and summarizes them, then apply those ideas to a small e-commerce dataset and the SportX tables designed on Day 19.

## What is included

- `JoinsAndAggregationsNotes.md` explains INNER, LEFT, RIGHT, FULL OUTER JOIN emulation, SELF JOIN, `UNION`, grouping, aggregate functions, WHERE/HAVING, and how to avoid inflated totals.
- `ECommerceWorkshop/` holds its own sample database schema and seed data.
- `joins.sql` answers ten e-commerce reporting questions.
- `project-reports.sql` contains five reports based on the Day 19 SportX schema.
- `ProjectReportsExplanation.md` explains the purpose and joins used by each SportX report.

## E-commerce data

The workshop includes customers, orders, order items, products, categories, suppliers, departments, and employees. It has customers with and without orders, a supplier with no products, a product without a supplier, a manager hierarchy, five order statuses, and multi-item orders. Departments and employees are included so the final report can summarize headcount and payroll without depending on another database.

The ten queries cover customers without orders, delivered revenue by category, category order value with HAVING, manager pairs, a full product/supplier list emulation, customer order counts, top products, order status counts, supplier product counts, and department payroll/headcount.

## SportX reports

The five reports cover tournament participation, fixture scorelines, player scoring contribution, referee workload, and tournament activity/scoring. Their source tables and join keys come from Day 19's proposed `day19_sportx` schema. They are not a claim that SportX is connected to MySQL.

While checking the Day 19 seed against its player-limit constraint, I found and corrected the minimum-player values for Badminton, Tennis, and Table Tennis from 5 to 1. The Day 19 root and `ProjectDatabase/` seed copies stay identical; this lets the schema constraints accept the sample rows.

## Run in MySQL

The scripts target MySQL 8.0.16+. From PowerShell in the `Daily_Tasks/day20` folder:

```powershell
mysql -u root -p --execute="source ECommerceWorkshop/schema.sql"
mysql -u root -p --execute="source ECommerceWorkshop/seed.sql"
mysql -u root -p --execute="source joins.sql"
mysql -u root -p --execute="source ../day19/schema.sql"
mysql -u root -p --execute="source ../day19/seed.sql"
mysql -u root -p --execute="source project-reports.sql"
```

Run the Day 19 project schema and seed into `day19_sportx` before `project-reports.sql`; the commands above use the Day 19 copies from the parent `Daily_Tasks` folder. Each schema script drops and recreates only its own practice tables. Re-run schema before seed to reset data. No MySQL client/server is available in the current environment; see `TestResults.md` for the actual SQLite compatibility checks and MySQL NOT RUN status.

## Conclusion

Joins answer questions across related tables, and aggregates turn detail rows into useful totals. Choosing the correct grouping grain helps keep those totals accurate.
