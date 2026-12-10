CREATE DATABASE IF NOT EXISTS online_course_enrollment CHARACTER SET utf8mb4;
USE online_course_enrollment;

CREATE TABLE Student (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    city VARCHAR(80) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE Course (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(120) NOT NULL UNIQUE,
    fee DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_course_fee CHECK (fee > 0)
) ENGINE = InnoDB;

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrolled_on DATE NOT NULL,
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES Student (student_id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES Course (course_id)
) ENGINE = InnoDB;

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id INT NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    status ENUM('PAID', 'PENDING') NOT NULL,
    paid_on DATE,
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id) REFERENCES Enrollment (enrollment_id),
    CONSTRAINT chk_payment_status CHECK (
        (status = 'PAID' AND amount > 0 AND paid_on IS NOT NULL)
        OR (status = 'PENDING' AND amount = 0 AND paid_on IS NULL)
    )
) ENGINE = InnoDB;
