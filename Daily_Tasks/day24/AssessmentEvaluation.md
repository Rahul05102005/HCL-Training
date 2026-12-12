# Suggested 100-mark practice rubric

No official SportX SQL checkpoint rubric was found in the repository. Use this allocation for a timed practice run. The test evidence shows what was verified and does not assign a trainer score.

| Area | Marks | What to assess |
| --- | ---: | --- |
| Database design and normalisation | 15 | Explain entity boundaries, cardinalities, normal forms, and retained stored totals. |
| Schema, keys and constraints | 15 | Choose suitable types and enforce unique values, valid references, and business rules. |
| Sample data and CRUD operations | 10 | Load valid parent and child rows and scope each write to the intended record. |
| JOIN queries | 20 | Use correct keys and join types. Preserve unmatched rows and avoid counting them twice. |
| Aggregations and reporting | 20 | Choose the right grouping level, aggregate measure, NULL treatment, and HAVING condition. |
| Views and indexing | 10 | Reuse the fixture view, justify index order, and read EXPLAIN accurately. |
| Transactions and verification | 10 | Demonstrate commit, partial rollback, full rollback, and reproducible result checks. |
| **Total** | **100** | |

Common mistakes include using COUNT(*) on an outer join when counting child rows, grouping after mixing roster and fixture rows, putting aggregate filters in WHERE, and trying to roll back after a commit.

For improvement, practise explaining where each report gets its row count, how the composite foreign keys prevent cross-tournament assignments, and which writes remain after rolling back to a savepoint. Repeat the index exercise with a larger dataset before drawing any performance conclusions.
