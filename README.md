# Employee Payroll System

A complete Java Swing + JDBC + MySQL employee payroll management system.

## Tech stack

- Java 17+
- Swing
- JDBC
- MySQL 8+
- Maven
- iText Core 9.2.0 for PDF payslips

## Modules

1. Employee management
2. Attendance management
3. Salary management
4. Payslip generation
5. Monthly payroll reports

## Database

Run:

```sql
SOURCE database/employee_payroll.sql;
```

Then update the database credentials in:

```text
src/main/java/com/payroll/config/DatabaseConnection.java
```

The default configuration is:

```text
URL      = jdbc:mysql://localhost:3306/employee_payroll
USERNAME = root
PASSWORD = root
```

You can also use environment variables:

```text
PAYROLL_DB_URL
PAYROLL_DB_USER
PAYROLL_DB_PASSWORD
```

## Run

From the project directory:

```bash
mvn clean compile
mvn exec:java
```

Or run `com.payroll.Main` directly from VS Code/IntelliJ/Eclipse.

## Main workflow

Employee -> Attendance -> Salary -> Payslip -> Reports

Salary formula:

```text
Net Salary = Basic Salary + Allowances + Overtime - Deductions
```

Generated PDF payslips are stored under:

```text
payslips/
```

## Important iText license note

iText Core is available under the AGPL. If this project is distributed or used in a way that is not compatible with the AGPL, review iText's licensing requirements and obtain the appropriate commercial license if necessary.
