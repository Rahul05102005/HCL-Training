# Reviewing the SQL reports

The initial queries are illustrative drafts. The prompts are examples for GitHub Copilot. The corrected statements are in [AISQLValidation.sql](AISQLValidation.sql) in the order below.

## 1. Customer order summary

**Requirement.** Show every customer, the number of delivered orders, and delivered spending.

**Prompt.** Using the Day 20 schema, group delivered line totals by order first. Count each delivered order once, including orders without lines. Keep customers with no deliveries and show zero spending.

**Illustrative draft**

```sql
SELECT c.customer_id, COUNT(o.order_id), SUM(i.quantity * i.unit_price_at_sale)
FROM customers AS c
JOIN orders AS o ON o.customer_id = c.customer_id
JOIN order_items AS i ON i.order_id = o.order_id
WHERE o.status = 'DELIVERED'
GROUP BY c.customer_id;
```

Both inner joins drop rows the report needs. A two-line delivery also contributes twice to the count.

**Corrected query.** [First statement](AISQLValidation.sql) left joins orders to items in a CTE that produces one row per delivered order. It left joins those rows to customers, counts the non-NULL delivered order IDs, and uses COALESCE for missing totals.

**PASS.** Expected and actual counts and totals were 101 (2, 1420.00), 102 (1, 1400.00), 103 (2, 445.00), 104 (1, 180.00), and 105–108 (0, 0.00). Adding an empty delivery for 107 changed its result to (1, 0.00).

## 2. Category revenue

**Requirement.** Show delivered revenue for each category, including those without sales.

**Prompt.** Join order lines to orders and products by their IDs. Sum quantity times recorded sale price by category for delivered orders. Join those subtotals to all categories and use zero for categories without deliveries.

**Illustrative draft**

```sql
SELECT c.category_id, SUM(p.unit_price)
FROM categories AS c
JOIN products AS p ON p.category_id = c.category_id
JOIN order_items AS i ON i.product_id = p.product_id
JOIN orders AS o ON o.order_id = i.order_id
WHERE o.status = 'DELIVERED'
GROUP BY c.category_id;
```

The catalogue price can differ from the price paid, and one line can represent multiple units. The join chain also drops categories with no delivered items.

**Corrected query.** [Second statement](AISQLValidation.sql) sums delivered quantity times sale price per category, then left joins the subtotal to all categories. The product-to-category relationship is sufficient even when the supplier is NULL.

**PASS.** Expected and actual revenue was Electronics 2850.00, Books 145.00, Home and Kitchen 240.00, and Sports 210.00. The extra category had 0.00 revenue. The Sports total includes a 30.00 line from a product without a supplier.

## 3. High-value categories

**Requirement.** Show only categories with an average delivered line value above 120.00.

**Prompt.** Calculate the average of quantity times sale price per category from delivered orders. Filter grouped results with HAVING, compare the unrounded average strictly above 120.00, and format it to two decimal places for display.

**Illustrative draft**

```sql
SELECT c.category_id, AVG(i.unit_price_at_sale)
FROM categories AS c
JOIN products AS p ON p.category_id = c.category_id
JOIN order_items AS i ON i.product_id = p.product_id
JOIN orders AS o ON o.order_id = i.order_id
WHERE o.status = 'DELIVERED' AND AVG(i.unit_price_at_sale) >= 120.00
GROUP BY c.category_id;
```

WHERE runs before groups exist, so the draft's aggregate is invalid there. It also averages unit prices and uses an inclusive threshold.

**Corrected query.** [Third statement](AISQLValidation.sql) filters delivered orders in WHERE, groups by category, and uses HAVING on the average of the full line values. The final cast affects display only.

**PASS.** Expected and actual output contained only Electronics at 570.00. Home and Kitchen at exactly 120.00 and the extra category with no sales were excluded.
