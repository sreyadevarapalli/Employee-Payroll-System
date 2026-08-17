package com.payroll.service;

import com.payroll.dao.EmployeeDAO;
import com.payroll.model.Employee;
import java.sql.SQLException;
import java.util.List;

public class EmployeeService {
    private final EmployeeDAO dao = new EmployeeDAO();

    public int add(Employee e) throws SQLException {
        validate(e);
        return dao.add(e);
    }

    public boolean update(Employee e) throws SQLException {
        validate(e);
        return dao.update(e);
    }

    public boolean delete(int id) throws SQLException {
        return dao.delete(id);
    }

    public Employee findById(int id) throws SQLException {
        return dao.findById(id);
    }

    public List<Employee> findAll() throws SQLException {
        return dao.findAll();
    }

    public List<Employee> search(String keyword) throws SQLException {
        return dao.search(keyword);
    }

    private void validate(Employee e) {
        if (e.getName() == null || e.getName().isBlank())
            throw new IllegalArgumentException("Employee name is required.");
        if (e.getEmail() == null || e.getEmail().isBlank())
            throw new IllegalArgumentException("Email is required.");
        if (e.getBasicSalary() < 0)
            throw new IllegalArgumentException("Basic salary cannot be negative.");
    }
}
