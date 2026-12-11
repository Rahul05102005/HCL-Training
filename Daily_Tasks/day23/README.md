# Day 23 – AI Integration (Modern Java + SQL)

I wrote down the expected answers first, then reviewed drafts for three Java pipelines and three SQL reports. The checks show how an answer can look reasonable while counting the wrong rows, including ineligible orders, or ranking the wrong customers.

## What I practised

- Write prompts with clear boundaries, units, and tie-breaking rules.
- Review Stream filters, grouping, collectors, and sorting without shared mutable state.
- Review SQL joins, row counts, totals, NULL handling, and aggregate filters.
- Compare each result with a known baseline and an edge case.

## Files

| File | Purpose |
| --- | --- |
| `AIStreamValidation.java` | In-stock products, order totals by status, and top customers |
| `AISQLValidation.sql` | Customer order summary, category revenue, and high-value categories, in that order |
| [StreamRequirements.md](StreamRequirements.md) and [SQLRequirements.md](SQLRequirements.md) | Business rules and hand-calculated expectations |
| [StreamValidation.md](StreamValidation.md) and [SQLValidation.md](SQLValidation.md) | Prompts, illustrative drafts, findings, and corrections |
| [AI-USAGE.md](AI-USAGE.md) | Java and SQL review log with examples from the SportX reporting code and schema |
| [TestResults.md](TestResults.md) and [CompletionChecklist.md](CompletionChecklist.md) | Observed results and verification checklist |

## Run the Java checks

Use JDK 21. From the Day 23 folder, run the standalone program. The checks throw an error if any result differs from its expected answer.

```text
javac AIStreamValidation.java
java AIStreamValidation
```

## Run the SQL reports

On a MySQL 8 scratch instance, open the Day 20 [schema](../day20/ECommerceWorkshop/schema.sql), then the [seed](../day20/ECommerceWorkshop/seed.sql), and finally [AISQLValidation.sql](AISQLValidation.sql) in Workbench. The Day 20 schema rebuilds the practice tables. Compare the three result grids with [SQLRequirements.md](SQLRequirements.md). To repeat the additional edge cases, follow the transaction steps in [TestResults.md](TestResults.md).

For review, start by asking what a single item in the stream or a single row in the query represents. Then verify the filters, grouping, and expected totals before accepting the result.
