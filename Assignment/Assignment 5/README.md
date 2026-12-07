# Assignment 5: SQL and Database

## Objective

Design and describe a small MySQL 8 database for student course enrollment. The exercise uses primary and foreign keys, sample records, filtering, joins, grouping, and transactions.

## Database overview

The database is named `hcl_student_enrollment`. It contains three InnoDB tables:

| Table | Purpose | Key columns |
| --- | --- | --- |
| `Student` | Stores each student's name, email, department, and age once. | `student_id` primary key; `email` is unique. |
| `Course` | Stores course names, duration in weeks, and fees once. | `course_id` primary key. |
| `Enrollment` | Connects students to courses and stores the date and mark. | `enrollment_id` primary key; `student_id` and `course_id` are foreign keys. |

The sample script contains 10 students, 5 courses, and 15 enrollments. Neil Thomas is intentionally left without an enrollment so the LEFT JOIN can show an un-enrolled student.

## Technologies

- MySQL 8
- InnoDB tables, foreign keys, constraints, and SQL transactions

## Project files

- `sql/student_database.sql` creates the database and tables, inserts sample rows, and contains all requested queries and transaction examples.
- `diagrams/student_database_schema.png` shows the keys and one-to-many relationships.
- `documentation/` explains the queries, normalization, and transactions.
- `output/QUERY_OUTPUT.md` records the actual execution availability and how to capture results.

## Execute the SQL

MySQL 8 is installed and its `MySQL80` service is running. The local client requires the MySQL root password, which is not available to this session; the passwordless connection check returned `ERROR 1045`. The assignment script was not executed here, and no query output has been invented.

To run the script on this computer, open **Command Prompt** in the `Assignment 5` folder and run:

```sh
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < sql\student_database.sql > output\mysql-run.txt 2>&1
```

Enter the MySQL password at the prompt; do not put it in the command or send it in chat. The script creates the `hcl_student_enrollment` database and uses `INSERT IGNORE` so the sample inserts can be repeated without duplicating existing keys. It does not drop existing tables or records. The transaction examples use a temporary InnoDB table and do not change the three assignment tables.

You can also open `sql/student_database.sql` in MySQL Workbench and execute the whole script in one connection. Keep the statements in order so the temporary-table transaction demo stays in the same session. Save the Workbench result grids or use the command above to capture the results to a text file.
