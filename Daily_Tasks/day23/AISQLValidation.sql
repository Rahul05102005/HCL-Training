USE day20_ecommerce;

WITH delivered_order_totals AS (
    SELECT o.order_id, o.customer_id,
           COALESCE(SUM(i.quantity * i.unit_price_at_sale), 0.00) AS order_total
    FROM orders AS o
    LEFT JOIN order_items AS i ON i.order_id = o.order_id
    WHERE o.status = 'DELIVERED'
    GROUP BY o.order_id, o.customer_id
)
SELECT c.customer_id, c.customer_name,
       COUNT(d.order_id) AS delivered_order_count,
       COALESCE(SUM(d.order_total), 0.00) AS total_spending
FROM customers AS c
LEFT JOIN delivered_order_totals AS d ON d.customer_id = c.customer_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;

WITH delivered_category_sales AS (
    SELECT p.category_id, SUM(i.quantity * i.unit_price_at_sale) AS revenue
    FROM order_items AS i
    JOIN orders AS o ON o.order_id = i.order_id
    JOIN products AS p ON p.product_id = i.product_id
    WHERE o.status = 'DELIVERED'
    GROUP BY p.category_id
)
SELECT c.category_id, c.category_name, COALESCE(s.revenue, 0.00) AS revenue
FROM categories AS c
LEFT JOIN delivered_category_sales AS s ON s.category_id = c.category_id
ORDER BY c.category_id;

SELECT c.category_id, c.category_name,
       CAST(AVG(i.quantity * i.unit_price_at_sale) AS DECIMAL(16, 2)) AS average_line_value
FROM categories AS c
JOIN products AS p ON p.category_id = c.category_id
JOIN order_items AS i ON i.product_id = p.product_id
JOIN orders AS o ON o.order_id = i.order_id
WHERE o.status = 'DELIVERED'
GROUP BY c.category_id, c.category_name
HAVING AVG(i.quantity * i.unit_price_at_sale) > 120.00
ORDER BY average_line_value DESC, c.category_id;
