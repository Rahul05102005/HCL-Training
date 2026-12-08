# Joins and Aggregations: Quick Notes

These examples use the Day 20 e-commerce tables. A join matches rows through related keys; an aggregate summarizes a set of rows.

## JOIN types

### INNER JOIN

Returns rows where the join condition matches on both sides. For example, only customers who have placed an order:

```sql
SELECT c.customer_name, o.order_id
FROM customers AS c
INNER JOIN orders AS o ON o.customer_id = c.customer_id;
```

### LEFT JOIN

Returns every left-side row and any matching right-side row. Missing right-side values appear as `NULL`:

```sql
SELECT c.customer_name, o.order_id
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id;
```

This is useful when customers without orders should remain in the result.

### RIGHT JOIN

Returns every right-side row and matching left-side values. In MySQL, this is similar to reversing the tables and using LEFT JOIN:

```sql
SELECT p.product_name, s.supplier_name
FROM products AS p
RIGHT JOIN suppliers AS s ON s.supplier_id = p.supplier_id;
```

Products are optional here, so every supplier appears, even when it supplies no products.

### FULL OUTER JOIN

A full outer join returns matches plus unmatched rows from both sides. MySQL does not provide a native FULL OUTER JOIN. Combine a left join with the unmatched rows from the right side:

```sql
SELECT p.product_name, s.supplier_name
FROM products AS p LEFT JOIN suppliers AS s ON s.supplier_id = p.supplier_id
UNION ALL
SELECT p.product_name, s.supplier_name
FROM suppliers AS s LEFT JOIN products AS p ON p.supplier_id = s.supplier_id
WHERE p.product_id IS NULL;
```

The `IS NULL` condition keeps only suppliers that found no product in the second half, so matched product/supplier pairs are not repeated.

`UNION` combines results and removes duplicate rows. `UNION ALL` combines results and keeps duplicates. `UNION ALL` is generally faster when the two parts are intentionally disjoint, as in the example above.

### SELF JOIN

A self join uses one table twice with different aliases. Here employees point to their manager through `manager_id`:

```sql
SELECT e.employee_name, m.employee_name AS manager_name
FROM employees AS e
LEFT JOIN employees AS m ON m.employee_id = e.manager_id;
```

LEFT JOIN keeps top-level employees whose manager is NULL.

## Aggregate functions and groups

- `COUNT(*)` counts result rows, including rows whose columns are NULL.
- `COUNT(column)` counts only rows where that column is not NULL. After a LEFT JOIN, `COUNT(o.order_id)` correctly returns zero for a customer without orders.
- `SUM(expression)` adds values, such as `quantity * unit_price_at_sale`.
- `AVG(expression)` finds the arithmetic mean of non-NULL values.
- `GROUP BY` makes one output group per distinct key. Use all selected non-aggregate columns in the grouping list for clear, portable SQL.
- A multi-column group, such as `GROUP BY category_id, order_id`, creates one group for each category within each order.

## WHERE and HAVING

`WHERE` filters individual rows before grouping. `HAVING` filters groups after aggregate values have been calculated.

```sql
SELECT category_id, SUM(unit_price_at_sale * quantity) AS revenue
FROM products
JOIN order_items USING (product_id)
WHERE quantity > 0
GROUP BY category_id
HAVING SUM(unit_price_at_sale * quantity) > 500;
```

The row condition on quantity belongs in WHERE. The revenue threshold depends on SUM, so it belongs in HAVING.

## Avoid inflated totals after joins

A one-to-many join repeats parent columns once for every child row. For example, joining an order to four items produces four rows for that order. Summing a header-level `order_total` after that join would count the order total four times.

Use the right grain for each measure:

- Sum line revenue (`quantity * unit_price_at_sale`) from `order_items`; each line appears once when joined to its one product and one order.
- To average category order value, first group item lines by `category_id, order_id`, then average those per-order subtotals. Day 20 Query 3 does this in a derived table.
- Use `COUNT(DISTINCT parent_id)` when joining multiple one-to-many branches and counting parent entities, as in the project participation report.
- Avoid joining unrelated one-to-many tables before summing. Aggregate each branch first, or use distinct entity IDs for counts.
