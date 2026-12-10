USE online_course_enrollment;

-- 1. WHERE: students from Chennai.
SELECT student_id, full_name, email
FROM Student WHERE city = 'Chennai' ORDER BY student_id;

-- 2. BETWEEN: enrollments in January, including both endpoints.
SELECT enrollment_id, student_id, course_id, enrolled_on
FROM Enrollment WHERE enrolled_on BETWEEN '2026-01-01' AND '2026-01-31'
ORDER BY enrolled_on, enrollment_id;

-- 3. INNER JOIN: list enrolled students with their courses.
SELECT e.enrollment_id, s.full_name, c.title, e.enrolled_on
FROM Enrollment AS e
INNER JOIN Student AS s ON s.student_id = e.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
ORDER BY e.enrollment_id;

-- 4. LEFT JOIN: include students who have yet to enroll.
SELECT s.student_id, s.full_name, c.title
FROM Student AS s
LEFT JOIN Enrollment AS e ON e.student_id = s.student_id
LEFT JOIN Course AS c ON c.course_id = e.course_id
ORDER BY s.student_id, c.title;

-- 5. GROUP BY: average course fee for each enrollment month.
SELECT DATE_FORMAT(e.enrolled_on, '%Y-%m') AS enrollment_month, AVG(c.fee) AS average_fee
FROM Enrollment AS e INNER JOIN Course AS c ON c.course_id = e.course_id
GROUP BY DATE_FORMAT(e.enrolled_on, '%Y-%m')
ORDER BY enrollment_month;

-- 6. COUNT: count enrollments per course, including empty courses.
SELECT c.course_id, c.title, COUNT(e.enrollment_id) AS enrollment_count
FROM Course AS c LEFT JOIN Enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.title ORDER BY c.course_id;

-- 7. HAVING: courses with three or more enrollments.
SELECT c.course_id, c.title, COUNT(e.enrollment_id) AS enrollment_count
FROM Course AS c INNER JOIN Enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.title HAVING COUNT(e.enrollment_id) >= 3
ORDER BY enrollment_count DESC, c.course_id;

-- 8. SUM: revenue actually received per course.
SELECT c.course_id, c.title, COALESCE(SUM(p.amount), 0.00) AS paid_revenue
FROM Course AS c
LEFT JOIN Enrollment AS e ON e.course_id = c.course_id
LEFT JOIN Payment AS p ON p.enrollment_id = e.enrollment_id AND p.status = 'PAID'
GROUP BY c.course_id, c.title ORDER BY c.course_id;

-- 9. VIEW: reusable enrollment and payment details.
CREATE OR REPLACE VIEW enrollment_payment_details AS
SELECT e.enrollment_id, s.full_name, c.title, e.enrolled_on, c.fee,
       COALESCE(p.status, 'MISSING') AS payment_status, p.paid_on
FROM Enrollment AS e
INNER JOIN Student AS s ON s.student_id = e.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
LEFT JOIN Payment AS p ON p.enrollment_id = e.enrollment_id;

SELECT * FROM enrollment_payment_details ORDER BY enrollment_id;

-- 10. INDEX: support lookups by enrollment date.
CREATE INDEX idx_enrollment_enrolled_on ON Enrollment (enrolled_on);
SHOW INDEX FROM Enrollment WHERE Key_name = 'idx_enrollment_enrolled_on';

-- 11. Unpaid enrollments include pending payments and missing payment rows.
SELECT e.enrollment_id, s.full_name, c.title, c.fee AS amount_due,
       COALESCE(p.status, 'MISSING') AS payment_status
FROM Enrollment AS e
INNER JOIN Student AS s ON s.student_id = e.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
LEFT JOIN Payment AS p ON p.enrollment_id = e.enrollment_id
WHERE p.status = 'PENDING' OR p.payment_id IS NULL
ORDER BY e.enrollment_id;

-- 12. Subquery: find courses priced above the average course fee.
SELECT course_id, title, fee
FROM Course
WHERE fee > (SELECT AVG(fee) FROM Course)
ORDER BY fee DESC, course_id;
