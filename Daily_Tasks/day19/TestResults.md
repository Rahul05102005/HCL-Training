# Day 19 Test Results

| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| Employee schema | Tables created successfully | MySQL is unavailable in this environment; schema reviewed statically | NOT RUN |
| Employee seed data | At least 30 employees inserted | Seed contains 30 distinct employee IDs, emails, and valid department IDs by static inspection; execution not run | NOT RUN |
| Department seed data | At least 5 departments inserted | Seed contains 5 department rows; execution not run | NOT RUN |
| Filtering queries | Correct results | Twelve queries reviewed for required predicates and seeded matches; MySQL execution not run | NOT RUN |
| Sorting queries | Correct ordering | ORDER BY and LIMIT syntax reviewed; execution not run | NOT RUN |
| JOIN queries | Correct related records | Join keys match declared PK/FK columns; execution not run | NOT RUN |
| Transaction practice | Correct transaction behavior | Session-local sandbox, explicit transaction statements, verification reads, and scoped predicates reviewed; commit/rollback behavior not executed | NOT RUN |
| Project schema | Tables created successfully | MySQL unavailable; DDL reviewed against Day 18 ERD and dependencies | NOT RUN |
| Project seed data | Valid records inserted | Recursive CTE inserts and FK order statically reviewed; record counts are encoded by sequence limits; MySQL execution not run | NOT RUN |
| Project queries | Valid CRUD/read examples | Query tables and joins reviewed against proposed schema; execution not run | NOT RUN |

Static inspection is not database execution. Do not treat these rows as passes until run against MySQL 8.0.16+.
