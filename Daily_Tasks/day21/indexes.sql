USE day20_ecommerce;

CREATE INDEX ix_orders_status_date ON orders (status, order_date) USING BTREE;
CREATE INDEX ix_customers_city ON customers (city) USING BTREE;
