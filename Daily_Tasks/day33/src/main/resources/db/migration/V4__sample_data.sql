INSERT INTO authors(id,name,email) VALUES
(1,'Jane Austen','jane@example.org'),(2,'Mary Shelley','mary@example.org'),(3,'Charles Dickens','charles@example.org');
INSERT INTO books(title,isbn,price,available_copies,author_id) VALUES
('Emma','9780141439587',299,3,1),
('Persuasion','9780141439686',249.50,2,1),
('Frankenstein','9780141439471',349,0,2),
('Oliver Twist','9780141439747',250,2,3),
('Great Expectations','9780141439563',375,4,3),
('Bleak House','9780141439723',420,2,3),
('Little Dorrit','9780141439969',275,1,3);
INSERT INTO students(id,name) VALUES (1,'Asha'),(2,'Ravi');
INSERT INTO courses(id,name) VALUES (1,'Java'),(2,'SQL');
INSERT INTO student_courses VALUES (1,1),(1,2),(2,1);
