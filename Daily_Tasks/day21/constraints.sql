USE day20_ecommerce;

-- A new order starts as pending when the caller leaves out its status.
ALTER TABLE orders ALTER COLUMN status SET DEFAULT 'PENDING';

ALTER TABLE customers
    ADD CONSTRAINT chk_customer_name_not_blank CHECK (CHAR_LENGTH(TRIM(customer_name)) > 0);

-- An order owns its line items. A customer with orders must be retained.
ALTER TABLE order_items DROP FOREIGN KEY fk_item_order;
ALTER TABLE order_items
    ADD CONSTRAINT fk_item_order FOREIGN KEY (order_id)
    REFERENCES orders (order_id) ON DELETE CASCADE;

ALTER TABLE orders DROP FOREIGN KEY fk_order_customer;
ALTER TABLE orders
    ADD CONSTRAINT fk_order_customer FOREIGN KEY (customer_id)
    REFERENCES customers (customer_id) ON DELETE RESTRICT;

-- Keep the product in the catalogue if its optional supplier is removed.
ALTER TABLE products DROP FOREIGN KEY fk_product_supplier;
ALTER TABLE products
    ADD CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id)
    REFERENCES suppliers (supplier_id) ON DELETE SET NULL;
