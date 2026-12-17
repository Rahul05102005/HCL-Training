-- A temporary InnoDB table keeps these examples local to your connection.
USE day22_bank;
SET @previous_autocommit = @@session.autocommit;
SET SESSION autocommit = 1;
CREATE TEMPORARY TABLE day22_stock_example (
    item_id INT PRIMARY KEY,
    quantity INT NOT NULL
) ENGINE = InnoDB;

INSERT INTO day22_stock_example VALUES (1, 10);
START TRANSACTION;
UPDATE day22_stock_example SET quantity = 12 WHERE item_id = 1;
COMMIT;

SET SESSION autocommit = 0;
UPDATE day22_stock_example SET quantity = 20 WHERE item_id = 1;
ROLLBACK;
SET SESSION autocommit = 1;

START TRANSACTION;
UPDATE day22_stock_example SET quantity = 13 WHERE item_id = 1;
SAVEPOINT after_restock;
UPDATE day22_stock_example SET quantity = 99 WHERE item_id = 1;
ROLLBACK TO SAVEPOINT after_restock;
COMMIT;
SELECT quantity AS final_quantity FROM day22_stock_example WHERE item_id = 1;

DROP TEMPORARY TABLE day22_stock_example;
SET SESSION autocommit = @previous_autocommit;
