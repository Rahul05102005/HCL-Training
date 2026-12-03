# Normalisation Worksheet: College Registrations

## Assumptions

- Each registration is for one student and one course; no multi-valued cells are used.
- A student may register for many courses, and a course may have many students.
- In this example there is only one registration per student/course pair (single academic offering); `registration_id` is also unique.
- Each course offering has one assigned faculty member; a faculty member may teach multiple courses.
- Course fee is the current fee for the course, not a historical negotiated fee. Payment status and registration date belong to the individual registration.
- Names and emails are ordinary single values. Emails are unique per student and per faculty member in this sample.

## Step 1: Original flat table

`college_registrations` initially stores every field in every registration row:

| registration_id | student_id | student_name | student_email | course_id | course_name | faculty_id | faculty_name | faculty_email | registration_date | course_fee | payment_status |
|---|---|---|---|---|---|---|---|---|---|---:|---|
| R1001 | S101 | Asha Rao | asha@college.edu | C201 | Database Systems | F11 | Meera Iyer | meera@college.edu | 2026-08-01 | 5000 | PAID |
| R1002 | S101 | Asha Rao | asha@college.edu | C202 | Java Programming | F12 | Arjun Das | arjun@college.edu | 2026-08-02 | 4500 | PENDING |
| R1003 | S102 | Ravi Shah | ravi@college.edu | C201 | Database Systems | F11 | Meera Iyer | meera@college.edu | 2026-08-03 | 5000 | PAID |
| R1004 | S103 | Nila Sen | nila@college.edu | C203 | Data Analytics | F11 | Meera Iyer | meera@college.edu | 2026-08-04 | 6000 | PENDING |
| R1005 | S102 | Ravi Shah | ravi@college.edu | C202 | Java Programming | F12 | Arjun Das | arjun@college.edu | 2026-08-05 | 4500 | PAID |

`registration_id` identifies each row. Under the stated one-offering assumption, `(student_id, course_id)` is another candidate key. Student, course, and faculty details repeat. Changing Meera's email in only some rows creates inconsistent values. If a course has no registrations, the flat table cannot hold its details. Deleting the only registration for C203 would also erase the only copy of C203 and faculty F11 details.

## Step 2: First Normal Form (1NF)

The displayed rows already have atomic cells and one course per row. `registration_id` is a unique row identifier; no comma-separated course lists are stored. Thus the flat table is in 1NF as shown. Repetition remains, and the values can still cause anomalies.

## Step 3: Second Normal Form (2NF)

The table has a single-column primary key `registration_id`, so strictly speaking it has no partial dependency on part of its primary key. However, it also has the composite candidate key `(student_id, course_id)`. Under that key, `student_name` and `student_email` depend only on `student_id`; `course_name`, `course_fee`, and `faculty_id` depend only on `course_id`. They do not depend on the whole student/course pair.

Separate those facts. Faculty name/email remain alongside the course for this stage to make the later transitive dependency explicit:

| Table | Columns (PK marked) | Dependencies at this stage |
|---|---|---|
| Student_2NF | **student_id**, student_name, student_email | Student details depend on student_id |
| Course_2NF | **course_id**, course_name, course_fee, faculty_id, faculty_name, faculty_email | Course and its assigned faculty details depend on course_id; faculty details still transitively depend through faculty_id |
| Registration_2NF | **registration_id**, student_id (FK), course_id (FK), registration_date, payment_status | Pair `(student_id, course_id)` is also unique; date/status depend on that registration |

The `registration_id` primary key is retained because the source contains a registration identifier. The pair is kept unique under the single-offering assumption.

## Step 4: Third Normal Form (3NF)

In `Course_2NF`, `course_id → faculty_id → faculty_name, faculty_email`. Faculty name and email are transitively dependent on the course key, so make Faculty its own table. The final relations are:

| Table | Columns | Primary key | Foreign keys | Other unique constraints |
|---|---|---|---|---|
| Student | student_id, student_name, student_email | `student_id` | — | `student_email` |
| Faculty | faculty_id, faculty_name, faculty_email | `faculty_id` | — | `faculty_email` |
| Course | course_id, course_name, faculty_id, course_fee | `course_id` | `faculty_id → Faculty.faculty_id` | None assumed for course name |
| Registration | registration_id, student_id, course_id, registration_date, payment_status | `registration_id` | `student_id → Student.student_id`; `course_id → Course.course_id` | `(student_id, course_id)` |

### Key choices and relationships

- The stable IDs from the source are the primary keys; they are short, unambiguous identifiers.
- Student and faculty email are candidate keys in this example and are declared unique, but are not chosen as primary keys because contact details can change.
- Course belongs to one Faculty in this simplified teaching assignment; Faculty to Course is 1:N.
- Registration is the junction relation between Student and Course: Student 1:N Registration and Course 1:N Registration together implement Student M:N Course.
- The registration pair is unique only for the stated single-offering data. If a student can retake the course, add `academic_term` (or offering_id) and make `(student_id, course_id, academic_term)` unique instead.
- There is no 1:1 relationship in these requirements, so none is invented.

### Normalisation summary

| Stage | Changes Made | Problems Solved |
|---|---|---|
| Original | One flat table, with repeated values | Repeated data and anomalies identified |
| 1NF | Atomic cell values; one registration per row | Repeating groups removed; values still repeated |
| 2NF | Student and course facts separated from registration; composite candidate key reviewed | Partial dependencies removed from the student/course registration facts |
| 3NF | Faculty facts moved to Faculty; Course keeps only faculty FK | Transitive dependency and faculty update anomaly removed |

In the final design, every non-key attribute depends on its table key, the whole key, and nothing but the key. The final ERD is in `CollegeRegistrationERD.md`.
