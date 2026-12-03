-- SQLite-compatible DDL for the final 3NF college registration design.
PRAGMA foreign_keys = ON;

CREATE TABLE Student (
    student_id TEXT PRIMARY KEY,
    student_name TEXT NOT NULL,
    student_email TEXT NOT NULL UNIQUE
);

CREATE TABLE Faculty (
    faculty_id TEXT PRIMARY KEY,
    faculty_name TEXT NOT NULL,
    faculty_email TEXT NOT NULL UNIQUE
);

CREATE TABLE Course (
    course_id TEXT PRIMARY KEY,
    course_name TEXT NOT NULL,
    faculty_id TEXT NOT NULL,
    course_fee NUMERIC NOT NULL CHECK (course_fee >= 0),
    FOREIGN KEY (faculty_id) REFERENCES Faculty(faculty_id)
);

CREATE TABLE Registration (
    registration_id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    course_id TEXT NOT NULL,
    registration_date TEXT NOT NULL,
    payment_status TEXT NOT NULL CHECK (payment_status IN ('PAID', 'PENDING', 'CANCELLED')),
    UNIQUE (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id) REFERENCES Course(course_id)
);

INSERT INTO Student VALUES
    ('S101', 'Asha Rao', 'asha@college.edu'),
    ('S102', 'Ravi Shah', 'ravi@college.edu'),
    ('S103', 'Nila Sen', 'nila@college.edu');

INSERT INTO Faculty VALUES
    ('F11', 'Meera Iyer', 'meera@college.edu'),
    ('F12', 'Arjun Das', 'arjun@college.edu');

INSERT INTO Course VALUES
    ('C201', 'Database Systems', 'F11', 5000),
    ('C202', 'Java Programming', 'F12', 4500),
    ('C203', 'Data Analytics', 'F11', 6000);

INSERT INTO Registration VALUES
    ('R1001', 'S101', 'C201', '2026-08-01', 'PAID'),
    ('R1002', 'S101', 'C202', '2026-08-02', 'PENDING'),
    ('R1003', 'S102', 'C201', '2026-08-03', 'PAID'),
    ('R1004', 'S103', 'C203', '2026-08-04', 'PENDING'),
    ('R1005', 'S102', 'C202', '2026-08-05', 'PAID');
