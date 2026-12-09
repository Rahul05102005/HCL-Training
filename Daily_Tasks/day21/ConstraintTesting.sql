USE day20_ecommerce;

-- Run in one session. Continue after each labeled, intentional error.
START TRANSACTION;
INSERT INTO customers VALUES (21001, 'Day 21 Shopper', 'shopper@day21.example', 'Pune', '2026-12-09');
INSERT INTO suppliers VALUES (21001, 'Day 21 Supply', 'supply@day21.example', 'Pune');
INSERT INTO products (product_id, category_id, supplier_id, product_name, sku, unit_price)
VALUES (21001, 1, 21001, 'Practice Mouse', 'DAY21-MOUSE', 25.00);
INSERT INTO orders (order_id, customer_id, order_date)
VALUES (21001, 21001, '2026-12-09');
INSERT INTO order_items VALUES (21001, 21001, 21001, 2, 25.00);

-- DEFAULT sets omitted values. It does not reject explicit values on its own.
SELECT status FROM orders WHERE order_id = 21001;
SELECT stock_quantity FROM products WHERE product_id = 21001;

-- 1. PRIMARY KEY (1062): customer ID already exists.
INSERT INTO customers VALUES (21001, 'Another Shopper', 'another@day21.example', 'Pune', '2026-12-09');
-- 2. UNIQUE (1062): a different ID cannot reuse the email.
INSERT INTO customers VALUES (21002, 'Another Shopper', 'shopper@day21.example', 'Pune', '2026-12-09');
-- 3. NOT NULL (1048): a customer needs a name.
UPDATE customers SET customer_name = NULL WHERE customer_id = 21001;
-- 4. New CHECK (3819): a name made of spaces is blank.
UPDATE customers SET customer_name = '   ' WHERE customer_id = 21001;
-- 5. Existing CHECK (3819): stock cannot be negative.
UPDATE products SET stock_quantity = -1 WHERE product_id = 21001;
-- 6. NOT NULL with DEFAULT (1048): explicit NULL does not request PENDING.
UPDATE orders SET status = NULL WHERE order_id = 21001;
-- 7. Customer FOREIGN KEY (1452): the customer must exist.
INSERT INTO orders (order_id, customer_id, order_date) VALUES (21002, 29999, '2026-12-09');
-- 8. Order item FOREIGN KEY (1452): the parent order must exist.
INSERT INTO order_items VALUES (21002, 29999, 21001, 1, 25.00);
-- 9. Supplier FOREIGN KEY (1452): a non-NULL supplier must exist.
UPDATE products SET supplier_id = 29999 WHERE product_id = 21001;

-- 10. RESTRICT (1451): the customer still has an order.
DELETE FROM customers WHERE customer_id = 21001;
SELECT COUNT(*) AS customer_rows_after_restrict FROM customers WHERE customer_id = 21001;
SELECT COUNT(*) AS order_rows_after_restrict FROM orders WHERE order_id = 21001;

-- SET NULL leaves the product in place and clears its supplier.
DELETE FROM suppliers WHERE supplier_id = 21001;
SELECT product_id, supplier_id FROM products WHERE product_id = 21001;

-- CASCADE removes the order's items.
DELETE FROM orders WHERE order_id = 21001;
SELECT COUNT(*) AS item_rows_after_cascade FROM order_items WHERE order_item_id = 21001;
ROLLBACK;
SELECT COUNT(*) AS test_customers_after_rollback FROM customers WHERE customer_id = 21001;
