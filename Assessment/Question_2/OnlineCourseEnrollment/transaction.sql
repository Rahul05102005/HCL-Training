USE online_course_enrollment;

-- Commit payment for seeded enrollment 3.
START TRANSACTION;

UPDATE Payment AS p
INNER JOIN Enrollment AS e ON e.enrollment_id = p.enrollment_id
INNER JOIN Course AS c ON c.course_id = e.course_id
SET p.status = 'PAID', p.amount = c.fee, p.paid_on = '2026-02-12'
WHERE p.enrollment_id = 3 AND p.status = 'PENDING';

COMMIT;

SELECT enrollment_id, status, amount, paid_on
FROM Payment WHERE enrollment_id = 3;

-- Attempt a payment for seeded enrollment 8 and undo it.
START TRANSACTION;

UPDATE Payment AS p
INNER JOIN Enrollment AS e ON e.enrollment_id = p.enrollment_id
INNER JOIN Course AS c ON c.course_id = e.course_id
SET p.status = 'PAID', p.amount = c.fee, p.paid_on = '2026-02-12'
WHERE p.enrollment_id = 8 AND p.status = 'PENDING';

SELECT enrollment_id, status, amount, paid_on
FROM Payment WHERE enrollment_id = 8;

ROLLBACK;

SELECT enrollment_id, status, amount, paid_on
FROM Payment WHERE enrollment_id = 8;

-- Demonstrate DELETE on the pending payment and restore it with ROLLBACK.
START TRANSACTION;

DELETE FROM Payment
WHERE enrollment_id = 8 AND status = 'PENDING';

SELECT COUNT(*) AS payment_rows_after_delete
FROM Payment WHERE enrollment_id = 8;

ROLLBACK;

SELECT COUNT(*) AS payment_rows_after_rollback
FROM Payment WHERE enrollment_id = 8;
