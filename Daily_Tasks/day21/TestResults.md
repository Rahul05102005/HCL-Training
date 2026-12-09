# Day 21 test results

I ran the scripts on an isolated MySQL Community Server 8.0.43 instance with the original Day 20 e-commerce and Day 19 SportX seed data.

## Constraints

The e-commerce setup inserts succeeded. All ten intentional rejections matched the expected errors.

| Test | Expected | Actual | Status |
| --- | --- | --- | --- |
| Insert duplicate customer ID | 1062 | 1062, `customers.PRIMARY` | PASS |
| Insert duplicate customer email | 1062 | 1062, `customers.uq_customer_email` | PASS |
| Update customer name to NULL | 1048 | 1048, `customer_name` cannot be null | PASS |
| Update customer name to spaces | 3819 | 3819, `chk_customer_name_not_blank` | PASS |
| Update stock to -1 | 3819 | 3819, `chk_product_stock` | PASS |
| Update order status to NULL | 1048 | 1048, `status` cannot be null | PASS |
| Insert order with missing customer | 1452 | 1452, `fk_order_customer` | PASS |
| Insert item with missing order | 1452 | 1452, `fk_item_order` | PASS |
| Update product to missing supplier | 1452 | 1452, `fk_product_supplier` | PASS |
| Delete customer with an order (RESTRICT) | 1451, both rows retained | 1451, one customer and one order remained | PASS |
| Omit status and stock on insert | PENDING and 0 | PENDING and 0 | PASS |
| Delete supplier (SET NULL) | Product survives with NULL supplier | Product 21001 remained with NULL supplier | PASS |
| Delete order (CASCADE) | Zero matching line items | 0 | PASS |
| Roll back the e-commerce test | No test customer remains | 0 matching rows | PASS |
| SportX valid standing upsert | One played match with one outcome | Played 1, won 1, drawn 0, lost 0 | PASS |
| SportX update played to 2 without adding an outcome | 3819 | 3819, `chk_standing_played_total` | PASS |
| Roll back the SportX test | Original standing restored | Played 1, won 0, drawn 1, lost 0 | PASS |

## EXPLAIN results

Before adding the two e-commerce indexes

```text
id  select_type  table      partitions  type  possible_keys  key   key_len  ref   rows  filtered  Extra
1   SIMPLE       orders     NULL        ALL   NULL           NULL  NULL     NULL  10    10.00     Using where; Using filesort
1   SIMPLE       customers  NULL        ALL   NULL           NULL  NULL     NULL  8     12.50     Using where
```

After adding the indexes

```text
id  select_type  table      partitions  type   possible_keys         key                    key_len  ref    rows  filtered  Extra
1   SIMPLE       orders     NULL        range  ix_orders_status_date ix_orders_status_date  4        NULL   2     100.00    Using where; Using index
1   SIMPLE       customers  NULL        ref    ix_customers_city     ix_customers_city      322      const  1     100.00    NULL
```

**PASS.** MySQL chose both indexes. The order query switched to a covering range scan, with estimated rows dropping from 10 to 2 and the separate sort disappearing. The city lookup switched from a table scan to an index lookup, with estimated rows dropping from 8 to 1. Elapsed time was not measured.

SportX index creation also passed. MySQL listed both columns in the correct order for each B-tree index.

## Views

| Check | Expected | Actual | Status |
| --- | --- | --- | --- |
| Create and replace the order view | Definition accepted both times | Both runs succeeded | PASS |
| Compare order 1001 to its line items | 1200.00 + 50.00 = 1250.00 | Aarav Menon, DELIVERED, 1250.00 | PASS |
| Read an order with no items | PENDING with a zero total | Order 21001, PENDING, 0.00 | PASS |
| Inspect order view columns | Only ID, name, date, status, and total | Exactly those five columns | PASS |
| Use a reporting account with view-only SELECT | Summary readable, customer email query denied | Summary returned 1250.00, base-table query raised 1142 | PASS |
| Create and query the SportX view | Tournament 1 returns fixture 1 with the original teams and 1–1 score | College 01 Hawks vs. College 01 Tigers, SportX Arena 01, Referee 01, COMPLETED, 1–1 | PASS |

**NOT RUN:** Elapsed-time benchmarking and SportX query-plan comparisons. The e-commerce plan comparison and all scripted demonstrations were executed.
