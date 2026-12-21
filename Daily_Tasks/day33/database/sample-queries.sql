SELECT DATABASE(), VERSION();
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
SELECT a.name, b.id, b.title, b.available_copies, b.version FROM authors a LEFT JOIN books b ON b.author_id=a.id ORDER BY a.id,b.id;
SELECT s.name AS student,c.name AS course FROM students s JOIN student_courses sc ON sc.student_id=s.id JOIN courses c ON c.id=sc.course_id ORDER BY s.id,c.id;
SELECT * FROM borrow_records ORDER BY id;
SELECT * FROM borrow_attempts ORDER BY id;
SELECT id,title,price FROM books ORDER BY title,id LIMIT 5 OFFSET 0;
