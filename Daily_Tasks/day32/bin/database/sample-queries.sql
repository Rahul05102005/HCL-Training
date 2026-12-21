SELECT DATABASE() AS current_schema, VERSION() AS mysql_version;
SHOW CREATE TABLE books;
SELECT * FROM books ORDER BY id;
SELECT * FROM books WHERE LOWER(author) LIKE '%aust%';
SELECT * FROM books WHERE LOWER(title) LIKE '%stein%';
SELECT * FROM books WHERE isbn = '9780141439587';
SELECT * FROM books WHERE price > 299 ORDER BY price, id;
SELECT * FROM books WHERE LOWER(author) = LOWER('Jane Austen') ORDER BY id;
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
