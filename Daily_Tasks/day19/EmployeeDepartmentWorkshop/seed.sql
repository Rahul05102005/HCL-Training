-- Execute after schema.sql. Re-run schema.sql first to reset this practice dataset.
USE hcl_day19_employee;

INSERT INTO departments (department_id, department_name, location) VALUES
(1, 'Engineering', 'Bengaluru'),
(2, 'Human Resources', 'Chennai'),
(3, 'Finance', 'Mumbai'),
(4, 'Marketing', 'Pune'),
(5, 'Operations', 'Hyderabad');

INSERT INTO employees
    (employee_id, employee_name, email, salary, hire_date, department_id, phone_number)
VALUES
(1, 'Aarav Menon', 'aarav.menon@example.com', 92000.00, '2021-02-15', 1, '9000000001'),
(2, 'Ananya Rao', 'ananya.rao@example.com', 88500.00, '2022-06-20', 1, NULL),
(3, 'Aditya Shah', 'aditya.shah@example.com', 76000.00, '2020-11-03', 1, '9000000003'),
(4, 'Aisha Nair', 'aisha.nair@example.com', 71500.00, '2023-01-09', 1, '9000000004'),
(5, 'Arjun Das', 'arjun.das@example.com', 64000.00, '2024-04-12', 1, NULL),
(6, 'Meera Iyer', 'meera.iyer@example.com', 68000.00, '2019-08-01', 2, '9000000006'),
(7, 'Rohan Patel', 'rohan.patel@example.com', 54000.00, '2022-03-14', 2, '9000000007'),
(8, 'Kavya Sen', 'kavya.sen@example.com', 51000.00, '2021-12-06', 2, NULL),
(9, 'Ishaan Roy', 'ishaan.roy@example.com', 47500.00, '2024-07-22', 2, '9000000009'),
(10, 'Diya Kapoor', 'diya.kapoor@example.com', 49500.00, '2023-10-02', 2, '9000000010'),
(11, 'Vikram Joshi', 'vikram.joshi@example.com', 105000.00, '2018-05-28', 3, '9000000011'),
(12, 'Sana Khan', 'sana.khan@example.com', 82000.00, '2020-09-17', 3, NULL),
(13, 'Nikhil Bose', 'nikhil.bose@example.com', 73500.00, '2022-02-07', 3, '9000000013'),
(14, 'Pooja Reddy', 'pooja.reddy@example.com', 61000.00, '2021-04-19', 3, '9000000014'),
(15, 'Kabir Sethi', 'kabir.sethi@example.com', 57000.00, '2024-01-15', 3, NULL),
(16, 'Tara Kulkarni', 'tara.kulkarni@example.com', 89000.00, '2019-06-11', 4, '9000000016'),
(17, 'Dev Malhotra', 'dev.malhotra@example.com', 72000.00, '2020-12-01', 4, '9000000017'),
(18, 'Leela Thomas', 'leela.thomas@example.com', 63500.00, '2022-08-24', 4, NULL),
(19, 'Omar Ali', 'omar.ali@example.com', 58500.00, '2023-05-08', 4, '9000000019'),
(20, 'Neha Pillai', 'neha.pillai@example.com', 52000.00, '2024-09-30', 4, '9000000020'),
(21, 'Sanjay Kumar', 'sanjay.kumar@example.com', 98000.00, '2017-01-10', 5, '9000000021'),
(22, 'Fatima Sheikh', 'fatima.sheikh@example.com', 77000.00, '2020-03-03', 5, NULL),
(23, 'Kiran Bhat', 'kiran.bhat@example.com', 69000.00, '2021-07-16', 5, '9000000023'),
(24, 'Maya Fernandes', 'maya.fernandes@example.com', 62000.00, '2022-11-21', 5, '9000000024'),
(25, 'Rahul Verma', 'rahul.verma@example.com', 56000.00, '2023-02-13', 5, NULL),
(26, 'Aditi Ghosh', 'aditi.ghosh@example.com', 83000.00, '2019-10-07', 1, '9000000026'),
(27, 'Manav Jain', 'manav.jain@example.com', 67500.00, '2022-05-02', 2, '9000000027'),
(28, 'Zoya Mirza', 'zoya.mirza@example.com', 71500.00, '2020-01-27', 3, NULL),
(29, 'Eshan Gupta', 'eshan.gupta@example.com', 60500.00, '2023-06-05', 4, '9000000029'),
(30, 'Avni Chawla', 'avni.chawla@example.com', 74500.00, '2021-09-13', 5, '9000000030');
