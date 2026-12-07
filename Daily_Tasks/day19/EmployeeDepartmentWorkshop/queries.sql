USE hcl_day19_employee;

-- 1. Display every employee and all stored columns.
SELECT * FROM employees ORDER BY employee_id;

-- 2. Salaries from 60,000 through 90,000 inclusive.
SELECT employee_id, employee_name, salary FROM employees
WHERE salary BETWEEN 60000 AND 90000 ORDER BY salary;

-- 3. Names beginning with A.
SELECT employee_id, employee_name FROM employees
WHERE employee_name LIKE 'A%' ORDER BY employee_name;

-- 4. Employees in Engineering (1) or Finance (3).
SELECT employee_id, employee_name, department_id FROM employees
WHERE department_id IN (1, 3) ORDER BY department_id, employee_name;

-- 5. Employees whose optional phone number was not provided.
SELECT employee_id, employee_name FROM employees
WHERE phone_number IS NULL ORDER BY employee_id;

-- 6. All employees from highest to lowest salary (employee ID breaks ties).
SELECT employee_id, employee_name, salary FROM employees
ORDER BY salary DESC, employee_id;

-- 7. Five highest-paid employees.
SELECT employee_id, employee_name, salary FROM employees
ORDER BY salary DESC, employee_id LIMIT 5;

-- 8. Employees hired during calendar year 2022.
SELECT employee_id, employee_name, hire_date FROM employees
WHERE hire_date BETWEEN '2022-01-01' AND '2022-12-31' ORDER BY hire_date;

-- 9. Names containing the substring 'ar' (case-insensitive under the default MySQL collation).
SELECT employee_id, employee_name FROM employees
WHERE employee_name LIKE '%ar%' ORDER BY employee_name;

-- 10. Employees earning above 80,000.
SELECT employee_id, employee_name, salary FROM employees
WHERE salary > 80000 ORDER BY salary DESC;

-- 11. Show each employee with the matching department name; unmatched departments are omitted.
SELECT e.employee_id, e.employee_name, d.department_name
FROM employees AS e INNER JOIN departments AS d
    ON d.department_id = e.department_id
ORDER BY d.department_name, e.employee_name;

-- 12. Show every department and its employees; a department with no employees would still appear.
SELECT d.department_id, d.department_name, e.employee_id, e.employee_name
FROM departments AS d LEFT JOIN employees AS e
    ON e.department_id = d.department_id
ORDER BY d.department_id, e.employee_name;
