-- Insert parent rows before dependent rows. Re-run schema.sql to reset this sample set.
USE day20_ecommerce;

INSERT INTO customers (customer_id, customer_name, email, city, signup_date) VALUES
(101, 'Aarav Menon', 'aarav.menon@shop.example', 'Bengaluru', '2025-01-12'),
(102, 'Meera Iyer', 'meera.iyer@shop.example', 'Chennai', '2025-02-08'),
(103, 'Rohan Patel', 'rohan.patel@shop.example', 'Mumbai', '2025-02-19'),
(104, 'Kavya Sen', 'kavya.sen@shop.example', 'Pune', '2025-03-04'),
(105, 'Ishaan Roy', 'ishaan.roy@shop.example', 'Hyderabad', '2025-03-20'),
(106, 'Diya Kapoor', 'diya.kapoor@shop.example', 'Delhi', '2025-04-01'),
(107, 'Neha Pillai', 'neha.pillai@shop.example', 'Kochi', '2025-04-14'),
(108, 'Kabir Sethi', 'kabir.sethi@shop.example', 'Jaipur', '2025-05-03');

INSERT INTO categories (category_id, category_name) VALUES
(1, 'Electronics'), (2, 'Books'), (3, 'Home and Kitchen'), (4, 'Sports');

INSERT INTO suppliers (supplier_id, supplier_name, email, city) VALUES
(1, 'Bright Tech Supply', 'contact@brighttech.example', 'Bengaluru'),
(2, 'Everyday Goods Co', 'hello@everydaygoods.example', 'Mumbai'),
(3, 'Campus Books', 'orders@campusbooks.example', 'Chennai'),
(4, 'Green Field Traders', 'sales@greenfield.example', 'Pune');

INSERT INTO departments (department_id, department_name) VALUES
(1, 'Sales'), (2, 'Customer Care'), (3, 'Operations');

INSERT INTO employees (employee_id, employee_name, email, department_id, manager_id, annual_salary) VALUES
(1, 'Ananya Rao', 'ananya.rao@shop.example', 1, NULL, 960000.00),
(2, 'Arjun Das', 'arjun.das@shop.example', 1, 1, 720000.00),
(3, 'Nila Thomas', 'nila.thomas@shop.example', 1, 1, 690000.00),
(4, 'Dev Malhotra', 'dev.malhotra@shop.example', 2, 1, 640000.00),
(5, 'Sana Khan', 'sana.khan@shop.example', 2, 4, 580000.00),
(6, 'Vikram Joshi', 'vikram.joshi@shop.example', 3, 1, 750000.00);

INSERT INTO products (product_id, category_id, supplier_id, product_name, sku, unit_price, stock_quantity) VALUES
(1, 1, 1, 'Laptop', 'ELEC-LAP-01', 1200.00, 12),
(2, 1, 2, 'Wireless Mouse', 'ELEC-MOU-02', 25.00, 80),
(3, 2, 3, 'Java Programming Guide', 'BOOK-JAV-03', 45.00, 40),
(4, 2, 3, 'SQL Handbook', 'BOOK-SQL-04', 55.00, 32),
(5, 3, 2, 'Coffee Maker', 'HOME-COF-05', 80.00, 18),
(6, 3, 1, 'Desk Lamp', 'HOME-LAM-06', 35.00, 27),
(7, 4, 2, 'Football', 'SPRT-FB-07', 30.00, 50),
(8, 4, 1, 'Tennis Racket', 'SPRT-TR-08', 150.00, 14),
(9, 1, 1, 'Headphones', 'ELEC-HP-09', 200.00, 22),
(10, 4, NULL, 'Steel Water Bottle', 'SPRT-WB-10', 15.00, 60);

INSERT INTO orders (order_id, customer_id, employee_id, order_date, status) VALUES
(1001, 101, 2, '2026-10-01', 'DELIVERED'),
(1002, 101, 3, '2026-11-02', 'DELIVERED'),
(1003, 102, 2, '2026-10-10', 'DELIVERED'),
(1004, 102, 3, '2026-11-12', 'SHIPPED'),
(1005, 103, 4, '2026-10-18', 'DELIVERED'),
(1006, 104, 5, '2026-10-22', 'DELIVERED'),
(1007, 105, 2, '2026-11-01', 'PROCESSING'),
(1008, 106, 3, '2026-11-04', 'CANCELLED'),
(1009, 103, 5, '2026-11-15', 'DELIVERED'),
(1010, 104, 4, '2026-11-20', 'PENDING');

INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price_at_sale) VALUES
(1, 1001, 1, 1, 1200.00), (2, 1001, 2, 2, 25.00),
(3, 1002, 3, 2, 45.00), (4, 1002, 5, 1, 80.00),
(5, 1003, 1, 1, 1200.00), (6, 1003, 9, 1, 200.00),
(7, 1004, 4, 1, 55.00), (8, 1004, 10, 2, 15.00),
(9, 1005, 5, 2, 80.00), (10, 1005, 7, 1, 30.00),
(11, 1006, 8, 1, 150.00), (12, 1006, 10, 2, 15.00),
(13, 1007, 6, 2, 35.00), (14, 1007, 3, 1, 45.00),
(15, 1008, 1, 1, 1200.00), (16, 1008, 8, 1, 150.00),
(17, 1009, 9, 1, 200.00), (18, 1009, 4, 1, 55.00),
(19, 1010, 2, 1, 25.00);
