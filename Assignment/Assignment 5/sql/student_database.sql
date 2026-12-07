-- HCL Java Training - Assignment 5: SQL and Database
-- Target: MySQL 8. This script creates a dedicated database and does not drop tables.

CREATE DATABASE IF NOT EXISTS hcl_student_enrollment
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE hcl_student_enrollment;

-- Student and Course hold details once. Enrollment links the two tables.
CREATE TABLE IF NOT EXISTS Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    department VARCHAR(80) NOT NULL,
    age TINYINT UNSIGNED NOT NULL,
    CONSTRAINT chk_student_age CHECK (age BETWEEN 16 AND 100)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS Course (
    course_id CHAR(4) PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL UNIQUE,
    course_duration SMALLINT UNSIGNED NOT NULL COMMENT 'Duration in weeks',
    course_fee DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_course_duration CHECK (course_duration > 0),
    CONSTRAINT chk_course_fee CHECK (course_fee >= 0)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id CHAR(4) NOT NULL,
    enrollment_date DATE NOT NULL,
    marks DECIMAL(5, 2) NOT NULL,
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT chk_enrollment_marks CHECK (marks BETWEEN 0 AND 100),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id)
        REFERENCES Student (student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id)
        REFERENCES Course (course_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- INSERT IGNORE makes the sample inserts safe to repeat when the keys already exist.
INSERT IGNORE INTO Student (student_id, student_name, email, department, age) VALUES
    (1001, 'Asha Menon', 'asha.menon@example.com', 'Computer Science', 20),
    (1002, 'Rohan Iyer', 'rohan.iyer@example.com', 'Computer Science', 21),
    (1003, 'Meera Shah', 'meera.shah@example.com', 'Information Technology', 19),
    (1004, 'Arjun Nair', 'arjun.nair@example.com', 'Electronics', 22),
    (1005, 'Priya Das', 'priya.das@example.com', 'Information Technology', 20),
    (1006, 'Kabir Rao', 'kabir.rao@example.com', 'Computer Science', 23),
    (1007, 'Ananya Bose', 'ananya.bose@example.com', 'Electronics', 18),
    (1008, 'Dev Patel', 'dev.patel@example.com', 'Mechanical', 21),
    (1009, 'Sara Khan', 'sara.khan@example.com', 'Computer Science', 19),
    (1010, 'Neil Thomas', 'neil.thomas@example.com', 'Civil', 20);

INSERT IGNORE INTO Course (course_id, course_name, course_duration, course_fee) VALUES
    ('C201', 'Java Programming', 12, 15000.00),
    ('C202', 'SQL and Database', 8, 12000.00),
    ('C203', 'Web Development', 10, 14000.00),
    ('C204', 'Data Structures', 12, 16000.00),
    ('C205', 'Cloud Fundamentals', 6, 10000.00);

INSERT IGNORE INTO Enrollment
    (enrollment_id, student_id, course_id, enrollment_date, marks) VALUES
    (5001, 1001, 'C201', '2026-01-10', 88.00),
    (5002, 1002, 'C201', '2026-01-11', 92.00),
    (5003, 1003, 'C201', '2026-01-12', 75.00),
    (5004, 1001, 'C202', '2026-02-01', 90.00),
    (5005, 1004, 'C202', '2026-02-02', 82.00),
    (5006, 1005, 'C202', '2026-02-03', 79.00),
    (5007, 1006, 'C202', '2026-02-04', 95.00),
    (5008, 1002, 'C203', '2026-02-15', 85.00),
    (5009, 1004, 'C203', '2026-02-16', 88.00),
    (5010, 1007, 'C203', '2026-02-17', 72.00),
    (5011, 1003, 'C204', '2026-03-01', 80.00),
    (5012, 1005, 'C204', '2026-03-02', 84.00),
    (5013, 1008, 'C204', '2026-03-03', 91.00),
    (5014, 1006, 'C205', '2026-03-12', 78.00),
    (5015, 1009, 'C205', '2026-03-13', 87.00);

-- Basic SELECT conditions.
-- WHERE: students in the Computer Science department.
SELECT student_id, student_name, department
FROM Student
WHERE department = 'Computer Science'
ORDER BY student_id;

-- IN: courses whose IDs match either of the listed values.
SELECT course_id, course_name
FROM Course
WHERE course_id IN ('C201', 'C202')
ORDER BY course_id;

-- BETWEEN: students whose ages are within the inclusive range 19 through 21.
SELECT student_id, student_name, age
FROM Student
WHERE age BETWEEN 19 AND 21
ORDER BY age, student_id;

-- LIKE: student names that begin with the letter A.
SELECT student_id, student_name
FROM Student
WHERE student_name LIKE 'A%'
ORDER BY student_id;

-- INNER JOIN: only students with an enrollment are included.
SELECT s.student_name, c.course_name, e.enrollment_date, e.marks
FROM Enrollment AS e
INNER JOIN Student AS s ON e.student_id = s.student_id
INNER JOIN Course AS c ON e.course_id = c.course_id
ORDER BY e.enrollment_id;

-- LEFT JOIN: every student is included; course columns are NULL when not enrolled.
SELECT s.student_id, s.student_name, c.course_name, e.enrollment_date, e.marks
FROM Student AS s
LEFT JOIN Enrollment AS e ON s.student_id = e.student_id
LEFT JOIN Course AS c ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;

-- Course report: keep all courses, count enrollments, and average their marks.
SELECT c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM Course AS c
LEFT JOIN Enrollment AS e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;

-- HAVING: show courses whose average mark is at least 85.
SELECT c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM Course AS c
INNER JOIN Enrollment AS e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING AVG(e.marks) >= 85
ORDER BY average_marks DESC;

-- Safe transaction examples in a temporary InnoDB table.
-- These test rows are isolated from Student, Course, and Enrollment.
DROP TEMPORARY TABLE IF EXISTS transaction_demo;
CREATE TEMPORARY TABLE transaction_demo (
    demo_id INT PRIMARY KEY,
    description VARCHAR(100) NOT NULL
) ENGINE = InnoDB;

-- COMMIT: this row remains visible after the transaction is committed.
START TRANSACTION;
INSERT INTO transaction_demo (demo_id, description)
VALUES (1, 'This row is committed');
COMMIT;

SELECT demo_id, description
FROM transaction_demo
WHERE demo_id = 1;

-- ROLLBACK: this second row is undone and is absent after rollback.
START TRANSACTION;
INSERT INTO transaction_demo (demo_id, description)
VALUES (2, 'This row is rolled back');

SELECT demo_id, description
FROM transaction_demo
WHERE demo_id = 2;

ROLLBACK;

SELECT demo_id, description
FROM transaction_demo
WHERE demo_id = 2;

DROP TEMPORARY TABLE transaction_demo;
