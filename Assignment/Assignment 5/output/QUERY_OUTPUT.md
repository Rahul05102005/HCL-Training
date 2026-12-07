# Query Output and Execution Status

## MySQL environment check

The local MySQL 8 client is installed at `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`. The Windows service `MySQL80` is running. The client reports version 8.0.43.

A read-only passwordless connection probe was attempted:

```text
mysql --protocol=TCP --host=127.0.0.1 --port=3306 --user=root --execute="SELECT VERSION() AS mysql_version, CURRENT_USER() AS connected_account;"
ERROR 1045 (28000): Access denied for user 'root'@'localhost' (using password: NO)
Exit code: 1
```

The database is available, but this session does not have the MySQL root password. No assignment SQL statement or transaction was executed, so this file does not contain fabricated result grids. The detailed environment output is in `mysql-availability-check.txt`.

## Source-level check (not a database result)

A static check of the SQL file found 10 student insert rows, 5 course insert rows, and 15 enrollment insert rows. All enrollment student IDs and course IDs match IDs present in the corresponding sample INSERT statements. This checks the script text only; it does not replace running the foreign-key constraints in MySQL. See `sql-static-check.txt` for the check output.

## Capture actual query and transaction output

From the `Assignment 5` folder, open **Command Prompt** and run:

```cmd
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < sql\student_database.sql > output\mysql-run.txt 2>&1
```

Type the MySQL password at its prompt. The command will run the script and save the real MySQL result grids and transaction output to `output/mysql-run.txt`. The password is not part of the command or the assignment files.
