USE day20_ecommerce;

-- 1. Return customers with no matching order; this includes customers 107 and 108.
SELECT c.customer_id, c.customer_name, c.email
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- 2. Delivered sales revenue by category. Each order item is counted once; cancelled and open orders are not recognized as sales.
SELECT c.category_id, c.category_name,
       SUM(oi.quantity * oi.unit_price_at_sale) AS delivered_revenue
FROM categories AS c
JOIN products AS p ON p.category_id = c.category_id
JOIN order_items AS oi ON oi.product_id = p.product_id
JOIN orders AS o ON o.order_id = oi.order_id
WHERE o.status = 'DELIVERED'
GROUP BY c.category_id, c.category_name
ORDER BY delivered_revenue DESC, c.category_name;

-- 3. Categories with average delivered category-order value above $100.
-- First sum each category within each order; then average those per-order subtotals.
SELECT c.category_id, c.category_name, AVG(per_order.category_subtotal) AS avg_category_order_value
FROM categories AS c
JOIN (
    SELECT p.category_id, oi.order_id,
           SUM(oi.quantity * oi.unit_price_at_sale) AS category_subtotal
    FROM products AS p
    JOIN order_items AS oi ON oi.product_id = p.product_id
    JOIN orders AS o ON o.order_id = oi.order_id
    WHERE o.status = 'DELIVERED'
    GROUP BY p.category_id, oi.order_id
) AS per_order ON per_order.category_id = c.category_id
GROUP BY c.category_id, c.category_name
HAVING AVG(per_order.category_subtotal) > 100.00
ORDER BY avg_category_order_value DESC;

-- 4. Show employees and their managers; Ananya has no manager and remains in the result.
SELECT e.employee_id, e.employee_name,
       m.employee_id AS manager_id, m.employee_name AS manager_name
FROM employees AS e
LEFT JOIN employees AS m ON m.employee_id = e.manager_id
ORDER BY e.employee_id;

-- 5. MySQL has no FULL OUTER JOIN. Combine product-led rows and supplier-only rows.
-- The NULL filter keeps each unmatched supplier once while preserving products with no supplier.
SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
FROM products AS p
LEFT JOIN suppliers AS s ON s.supplier_id = p.supplier_id
UNION ALL
SELECT NULL AS product_id, NULL AS product_name, s.supplier_id, s.supplier_name
FROM suppliers AS s
LEFT JOIN products AS p ON p.supplier_id = s.supplier_id
WHERE p.product_id IS NULL
ORDER BY 3, 1;

-- 6. Count orders per customer; COUNT(order_id) returns zero for customers with no orders.
SELECT c.customer_id, c.customer_name, COUNT(o.order_id) AS order_count
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;

-- 7. Rank products by recognized delivered sales, using the historical unit price on each order item.
SELECT p.product_id, p.product_name,
       SUM(oi.quantity * oi.unit_price_at_sale) AS delivered_revenue
FROM products AS p
JOIN order_items AS oi ON oi.product_id = p.product_id
JOIN orders AS o ON o.order_id = oi.order_id
WHERE o.status = 'DELIVERED'
GROUP BY p.product_id, p.product_name
ORDER BY delivered_revenue DESC, p.product_id
LIMIT 5;

-- 8. Count orders in every status represented by the order table.
SELECT status, COUNT(*) AS order_count
FROM orders
GROUP BY status
ORDER BY status;

-- 9. Count products supplied by each supplier; suppliers with none show zero.
SELECT s.supplier_id, s.supplier_name, COUNT(p.product_id) AS product_count
FROM suppliers AS s
LEFT JOIN products AS p ON p.supplier_id = s.supplier_id
GROUP BY s.supplier_id, s.supplier_name
ORDER BY s.supplier_id;

-- 10. Summarize headcount and annual payroll by department; COUNT(*) would count a NULL-extended row, so count employee IDs.
SELECT d.department_id, d.department_name,
       COUNT(e.employee_id) AS employee_count,
       COALESCE(SUM(e.annual_salary), 0) AS annual_payroll,
       AVG(e.annual_salary) AS average_salary
FROM departments AS d
LEFT JOIN employees AS e ON e.department_id = d.department_id
GROUP BY d.department_id, d.department_name
ORDER BY d.department_id;
