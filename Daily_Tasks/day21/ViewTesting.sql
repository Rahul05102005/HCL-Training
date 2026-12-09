USE day20_ecommerce;

-- Expect order 1001 to total 1250.00 (1200 + 2 * 25).
SELECT * FROM vw_order_summary WHERE order_id = 1001;
SELECT product_id, quantity, unit_price_at_sale,
       quantity * unit_price_at_sale AS line_total
FROM order_items WHERE order_id = 1001 ORDER BY order_item_id;

-- The column list should exclude customer email and employee details.
SHOW COLUMNS FROM vw_order_summary;

START TRANSACTION;
INSERT INTO orders (order_id, customer_id, order_date)
VALUES (21001, 101, '2026-12-09');
SELECT * FROM vw_order_summary WHERE order_id = 21001;
ROLLBACK;
