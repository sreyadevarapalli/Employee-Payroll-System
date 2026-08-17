CREATE DATABASE IF NOT EXISTS employee_payroll;
USE employee_payroll;

DROP TABLE IF EXISTS payslips;
DROP TABLE IF EXISTS salary;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS employees;

CREATE TABLE employees (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(20),
    department VARCHAR(100),
    designation VARCHAR(100),
    joining_date DATE,
    basic_salary DECIMAL(12,2) NOT NULL DEFAULT 0.00
);

CREATE TABLE attendance (
    attendance_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('PRESENT','ABSENT','LEAVE','HALF_DAY') NOT NULL,
    CONSTRAINT fk_attendance_employee
        FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_employee_attendance
        UNIQUE (employee_id, attendance_date)
);

CREATE TABLE salary (
    salary_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    basic_salary DECIMAL(12,2) NOT NULL,
    allowances DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    overtime DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    deductions DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    net_salary DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_salary_employee
        FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_employee_salary_month
        UNIQUE (employee_id, month, year),
    CONSTRAINT chk_salary_month CHECK (month BETWEEN 1 AND 12)
);

CREATE TABLE payslips (
    payslip_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    net_salary DECIMAL(12,2) NOT NULL,
    generated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payslip_employee
        FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_employee_payslip_month
        UNIQUE (employee_id, month, year),
    CONSTRAINT chk_payslip_month CHECK (month BETWEEN 1 AND 12)
);

-- Sample employees
INSERT INTO employees
(name, email, phone, department, designation, joining_date, basic_salary)
VALUES
('Sreya Devarapalli', 'sreya@example.com', '9876543210', 'IT', 'Software Engineer', '2024-06-10', 45000.00),
('Rahul Kumar', 'rahul@example.com', '9876501234', 'HR', 'HR Executive', '2025-01-15', 38000.00);

-- Sample attendance
INSERT INTO attendance (employee_id, attendance_date, status)
VALUES
(1, '2026-08-01', 'PRESENT'),
(1, '2026-08-02', 'PRESENT'),
(1, '2026-08-03', 'LEAVE'),
(2, '2026-08-01', 'PRESENT'),
(2, '2026-08-02', 'ABSENT');

-- Sample salary
INSERT INTO salary
(employee_id, month, year, basic_salary, allowances, overtime, deductions, net_salary)
VALUES
(1, 8, 2026, 45000.00, 5000.00, 1500.00, 2000.00, 49500.00),
(2, 8, 2026, 38000.00, 3500.00, 500.00, 1500.00, 40500.00);
