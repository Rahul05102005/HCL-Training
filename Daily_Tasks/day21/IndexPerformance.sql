USE day20_ecommerce;

-- Run before indexes.sql to capture the baseline, then run again after it.
SHOW INDEX FROM orders;
EXPLAIN SELECT order_id, order_date
FROM orders
WHERE status = 'DELIVERED' AND order_date >= '2026-11-01'
  AND order_date < '2026-12-01'
ORDER BY order_date;

SHOW INDEX FROM customers;
EXPLAIN SELECT customer_id, customer_name
FROM customers
WHERE city = 'Bengaluru';
