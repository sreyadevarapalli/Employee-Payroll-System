package com.payroll.service;

import com.payroll.dao.SalaryDAO;
import com.payroll.model.Employee;
import com.payroll.model.Salary;
import java.sql.SQLException;
import java.util.List;

public class SalaryService {
    private final SalaryDAO dao = new SalaryDAO();

    public Salary createSalary(Employee employee, int month, int year,
                               double allowances, double overtime, double deductions) {
        if (employee == null) throw new IllegalArgumentException("Employee is required.");
        if (month < 1 || month > 12) throw new IllegalArgumentException("Month must be 1-12.");
        if (year < 2000) throw new IllegalArgumentException("Invalid year.");
        if (allowances < 0 || overtime < 0 || deductions < 0)
            throw new IllegalArgumentException("Salary components cannot be negative.");

        double net = employee.getBasicSalary() + allowances + overtime - deductions;

        Salary salary = new Salary(
                0, employee.getEmployeeId(), month, year,
                employee.getBasicSalary(), allowances, overtime, deductions, net
        );

        try {
            dao.addOrUpdate(salary);
            return salary;
        } catch (SQLException ex) {
            throw new RuntimeException("Unable to save salary: " + ex.getMessage(), ex);
        }
    }

    public boolean update(Salary salary) throws SQLException {
        salary.setNetSalary(
                salary.getBasicSalary() + salary.getAllowances()
                + salary.getOvertime() - salary.getDeductions()
        );
        return dao.update(salary);
    }

    public boolean delete(int id) throws SQLException {
        return dao.delete(id);
    }

    public Salary findByEmployeeMonth(int employeeId, int month, int year) throws SQLException {
        return dao.findByEmployeeMonth(employeeId, month, year);
    }

    public List<Salary> findAll() throws SQLException {
        return dao.findAll();
    }

    public List<Salary> findByMonthYear(int month, int year) throws SQLException {
        return dao.findByMonthYear(month, year);
    }
}
