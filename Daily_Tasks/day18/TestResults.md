# Day 18 Test Results

| Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|
| Flat table review | Repeated data identified | Student, course, and faculty details repeat across five registration rows; anomalies are described | PASS |
| 1NF conversion | Atomic values | One student and one course per row; no list-valued cells | PASS |
| 2NF conversion | Partial dependencies removed | Composite candidate `(student_id, course_id)` reviewed; student/course facts separated; single-column registration ID limitation explained | PASS |
| 3NF conversion | Transitive dependencies removed | Faculty details moved to Faculty; Course retains faculty FK only | PASS |
| Primary key review | Keys uniquely identify rows | Stable IDs are PKs; registration ID unique; student/course pair unique under stated sample assumption | PASS |
| Foreign key review | References are valid | Each documented FK points to a declared PK; nullability is called out for optional SportX links | PASS |
| College ER diagram | Matches normalized schema | Mermaid entities and relationships correspond to Student, Faculty, Course, Registration; cardinalities match FKs | PASS |
| Project ER diagram | Matches actual project entities | Compared with Core Java class fields and service associations; marked as proposed because no database schema/list is checked in | PASS |
| SQL DDL execution and sample rows | DDL creates the normalized tables and sample rows | Node.js v22.17.0 `node:sqlite` ran `college-schema.sql`; 3 students, 2 faculty, 3 courses, and 5 registrations loaded | PASS |
| SQL foreign-key integrity | All sample references resolve | `PRAGMA foreign_key_check`: 0 violations | PASS |
| SQL uniqueness and FK constraints | Duplicate student/course pair and missing student rejected | Both invalid inserts raised SQLite constraint errors as expected | PASS |
| Existing project functionality | Unchanged by Day 18 | No application files or database configuration modified | PASS |
