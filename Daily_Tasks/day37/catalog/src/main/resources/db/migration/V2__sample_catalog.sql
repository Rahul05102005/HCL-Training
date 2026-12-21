INSERT INTO authors(name) VALUES ('Mary Shelley');
INSERT INTO books(title,author_id,copies,version)
SELECT 'Frankenstein', id, 2, 0 FROM authors WHERE name='Mary Shelley';
