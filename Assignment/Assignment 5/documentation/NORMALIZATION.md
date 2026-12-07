# Database Normalization

Normalization is a way of arranging data so each fact is stored in the right place and is not needlessly repeated. It makes updates easier and helps prevent conflicting copies of the same information.

## How the tables are separated

- `Student` stores a student's details once, identified by `student_id`.
- `Course` stores course details once, identified by `course_id`.
- `Enrollment` records the relationship between a student and a course. It also stores facts that belong to that particular enrollment, such as its date and mark.

A student may take several courses, and a course may have several students. `Enrollment` acts as a junction table for this many-to-many relationship. Its `student_id` and `course_id` columns point to the matching rows in the other tables. The unique constraint on `(student_id, course_id)` prevents the same student-course pairing from being entered twice.

## Keys and consistency

The primary key uniquely identifies each row. The foreign keys require an enrollment to refer to an existing student and an existing course. `ON DELETE RESTRICT` prevents a referenced student or course from being removed while enrollments still point to it; `ON UPDATE CASCADE` carries a changed key through the relationship.

## Why this avoids duplicate data

A student's email and department are stored in `Student`, not copied into every enrollment row. A course's name and fee are stored in `Course`, not repeated for each student taking it. Enrollment rows store only the IDs plus enrollment-specific values. This reduces repeated data and makes it less likely that one copy is updated while another is forgotten.

The schema diagram is saved at `../diagrams/student_database_schema.png`.
