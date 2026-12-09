USE day20_ecommerce;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW vw_order_summary AS
SELECT o.order_id, c.customer_name, o.order_date, o.status,
       COALESCE(SUM(i.quantity * i.unit_price_at_sale), 0.00) AS order_total
FROM orders AS o
JOIN customers AS c ON c.customer_id = o.customer_id
LEFT JOIN order_items AS i ON i.order_id = o.order_id
GROUP BY o.order_id, c.customer_name, o.order_date, o.status;
