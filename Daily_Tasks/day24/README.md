# Day 24 – Assessment 2: SQL Checkpoint

This 2.5-hour practice assessment uses SportX's proposed MySQL database. It covers relational design, keys, CRUD, filtering, joins, aggregates, views, indexes, and transactions. The Core Java application uses in-memory storage.

## Files

| File | Purpose |
| --- | --- |
| [schema.sql](schema.sql) | Twelve tables, business constraints, three reporting indexes, and the fixture summary view |
| [seed.sql](seed.sql) | 47 sample rows across all twelve tables |
| [queries.sql](queries.sql) | Ten numbered solutions, including a venue transaction and an execution plan |
| [AssessmentQuestions.md](AssessmentQuestions.md) | Practice questions covering the calendar, rosters, fixtures, scoring, referee coverage, and venue CRUD |
| [AssessmentAnswers.md](AssessmentAnswers.md) | Reasoning and expected answers for each question |
| [DatabaseDesignReview.md](DatabaseDesignReview.md) | Keys, relationships, normalisation, and ER diagram |
| [TestResults.md](TestResults.md) | Actual MySQL results and constraint checks |
| [AssessmentEvaluation.md](AssessmentEvaluation.md) | Suggested 100-mark rubric |
| [CompletionChecklist.md](CompletionChecklist.md) | Completed requirements and verification |

## Run and verify in MySQL Workbench

Use MySQL 8.0.16 or newer and a fresh practice connection. Run `schema.sql`, then `seed.sql`, then `queries.sql`. The scripts use the dedicated `day24_sportx` schema. For a second run of the reports, reuse the existing seed and run only `queries.sql`. To rebuild the schema and seed, use a fresh scratch instance.

Follow each numbered result header and compare the grids with the answer sheet. Q10 reserves venue ID 24001 and field 99 in tournament 3. It commits the temporary venue, checks rollback, then commits its removal. Use the original practice data and stop on any unexpected error. If interrupted, roll back any open transaction before checking whether the practice venue still exists.

## Practise in 150 minutes

Open the questions first. Try each question independently and use the answer sheet afterward to compare the rows, the calculations, and the design choices.

| Activity | Minutes |
| --- | ---: |
| Understand the requirements and inspect the schema | 15 |
| Design the tables and review normalisation | 20 |
| Create the schema and insert the sample data | 25 |
| Solve the ten business questions | 60 |
| Verify queries and transactions | 20 |
| Review and prepare the submission | 10 |
| **Total** | **150** |
