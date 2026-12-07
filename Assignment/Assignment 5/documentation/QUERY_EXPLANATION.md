# Query Explanations

The SQL for these examples is in `../sql/student_database.sql`. The statements use `ORDER BY` so rows appear in a predictable order.

## WHERE

```sql
SELECT student_id, student_name, department
FROM Student
WHERE department = 'Computer Science'
ORDER BY student_id;
```

`WHERE` filters rows using one condition. This query keeps only students in Computer Science.

## IN

```sql
SELECT course_id, course_name
FROM Course
WHERE course_id IN ('C201', 'C202')
ORDER BY course_id;
```

`IN` is a short way to check whether a value matches one of several listed values. Here it selects the Java Programming and SQL and Database courses by ID.

## BETWEEN

```sql
SELECT student_id, student_name, age
FROM Student
WHERE age BETWEEN 19 AND 21
ORDER BY age, student_id;
```

`BETWEEN` includes both end points. This query selects students aged 19, 20, or 21.

## LIKE

```sql
SELECT student_id, student_name
FROM Student
WHERE student_name LIKE 'A%'
ORDER BY student_id;
```

`LIKE` searches text using a pattern. `%` means any number of following characters, so `A%` matches names starting with A.

## INNER JOIN

The INNER JOIN query connects `Enrollment` to `Student` and `Course` using their keys. It shows a row only when a matching enrollment exists, with student name, course name, enrollment date, and marks.

## LEFT JOIN

The LEFT JOIN query starts with `Student` and keeps every student. Matching course information is included when it exists; the course and enrollment columns are `NULL` when a student has no enrollment. Neil Thomas is the sample student without an enrollment.

## GROUP BY, COUNT, AVG, and HAVING

The course report groups enrollments by course, counts enrollment IDs, and averages marks. The report query uses a LEFT JOIN so a course with no enrollments would still appear with a count of zero and an empty average. A second query uses `HAVING AVG(e.marks) >= 85` to keep courses whose group average is at least 85. `HAVING` filters grouped results after the grouping is calculated.

## Execution note

MySQL 8 is installed and running, but the local connection requires the root password. The passwordless probe was denied, so these queries have not been run in this session. See `../output/QUERY_OUTPUT.md` for the observed check and instructions for capturing actual results after authenticating locally.
