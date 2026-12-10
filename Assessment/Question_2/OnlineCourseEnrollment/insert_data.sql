USE online_course_enrollment;
START TRANSACTION;

INSERT INTO Student (student_id, full_name, email, city) VALUES
    (1, 'Asha Rao', 'asha@example.com', 'Chennai'),
    (2, 'Bala Kumar', 'bala@example.com', 'Pune'),
    (3, 'Charu Patel', 'charu@example.com', 'Delhi'),
    (4, 'Dev Shah', 'dev@example.com', 'Chennai'),
    (5, 'Esha Nair', 'esha@example.com', 'Pune'),
    (6, 'Farhan Ali', 'farhan@example.com', 'Delhi'),
    (7, 'Gita Menon', 'gita@example.com', 'Chennai'),
    (8, 'Hari Das', 'hari@example.com', 'Pune'),
    (9, 'Isha Sen', 'isha@example.com', 'Delhi'),
    (10, 'Jai Singh', 'jai@example.com', 'Chennai');

INSERT INTO Course (course_id, title, fee) VALUES
    (1, 'Java Fundamentals', 1500.00),
    (2, 'SQL Essentials', 1200.00),
    (3, 'Web Development', 1800.00),
    (4, 'Data Analytics', 2000.00),
    (5, 'Cloud Basics', 1600.00);

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrolled_on) VALUES
    (1, 1, 1, '2026-01-03'),
    (2, 1, 2, '2026-01-05'),
    (3, 2, 1, '2026-01-06'),
    (4, 2, 3, '2026-01-08'),
    (5, 3, 2, '2026-01-10'),
    (6, 3, 4, '2026-01-11'),
    (7, 4, 1, '2026-01-12'),
    (8, 4, 2, '2026-01-15'),
    (9, 5, 3, '2026-01-18'),
    (10, 5, 4, '2026-01-22'),
    (11, 6, 1, '2026-01-26'),
    (12, 7, 2, '2026-02-01'),
    (13, 8, 3, '2026-02-05'),
    (14, 9, 4, '2026-02-08'),
    (15, 9, 1, '2026-02-11');

INSERT INTO Payment (enrollment_id, amount, status, paid_on) VALUES
    (1, 1500.00, 'PAID', '2026-01-03'),
    (2, 1200.00, 'PAID', '2026-01-05'),
    (3, 0.00, 'PENDING', NULL),
    (4, 1800.00, 'PAID', '2026-01-08'),
    (5, 1200.00, 'PAID', '2026-01-10'),
    (6, 2000.00, 'PAID', '2026-01-11'),
    (7, 1500.00, 'PAID', '2026-01-12'),
    (8, 0.00, 'PENDING', NULL),
    (9, 1800.00, 'PAID', '2026-01-18'),
    (10, 2000.00, 'PAID', '2026-01-22'),
    (11, 1500.00, 'PAID', '2026-01-26'),
    (12, 1200.00, 'PAID', '2026-02-01'),
    (13, 0.00, 'PENDING', NULL),
    (14, 2000.00, 'PAID', '2026-02-08'),
    (15, 1500.00, 'PAID', '2026-02-11');

COMMIT;
