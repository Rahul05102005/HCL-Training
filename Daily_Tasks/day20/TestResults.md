# Day 20 Test Results

| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| E-commerce schema | All tables created | MySQL 8.0.43 created all eight tables in the isolated `day20_ecommerce_verify_20261208_a1` database | PASS |
| E-commerce seed data | Valid sample data inserted | MySQL loaded 8 customers, 4 categories, 4 suppliers, 3 departments, 6 employees, 10 products, 10 orders, and 19 order items | PASS |
| Customers without orders | Correct unmatched customers | Query returned customers 107 and 108 | PASS |
| Category revenue | Correct revenue totals | Delivered revenue: Electronics $2,850; Home and Kitchen $240; Sports $210; Books $145 | PASS |
| GROUP BY and HAVING | Correct grouped results | Per-category/per-order subtotals were averaged; Electronics $950, Home and Kitchen $120, and Sports $105 exceeded the $100 HAVING threshold | PASS |
| Employee self join | Correct manager relationships | Returned all six employees, including the top-level employee without a manager | PASS |
| FULL OUTER JOIN emulation | Both unmatched sides included | Returned product 10 without supplier and supplier 4 without products; matched pairs appeared once | PASS |
| Remaining e-commerce queries | Correct query results | MySQL executed customer counts, top five, status counts, supplier counts, and department summaries; all ten e-commerce queries returned results | PASS |
| Five project reports | All reports execute correctly | MySQL executed against the Day 19 schema and seed in isolated `day19_sportx_verify_20261208_a1`; rows returned: participation 20, scorelines 20, player performance 40, referee workload 20, tournament summary 20 | PASS |
| Duplicate row validation | No unintended duplicates or inflated totals | Participation uses DISTINCT counts; category AOV groups category/order before AVG; revenue sums item lines | PASS |
| MySQL execution | All files execute in MySQL 8.0.16+ | All schema, seed, and query/report scripts ran successfully in MySQL 8.0.43 Workbench. E-commerce verification totals: 8 customers, 10 products, 10 orders, 19 order items. SportX verification totals: 20 sports, 20 tournaments, 80 people, 40 teams, 20 fixtures. | PASS |

For MySQL verification, the scripts were run in MySQL Workbench 8.0.43 using newly created, isolated verification databases. The existing `day20_ecommerce` and `day19_sportx` databases were not targeted. The prior SQLite compatibility run remains documented as an additional cross-check; it is not being used as a substitute for MySQL execution.
