package com.payroll.dao;

import com.payroll.config.DatabaseConnection;
import com.payroll.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public int add(Employee e) throws SQLException {
        String sql = """
            INSERT INTO employees
            (name, email, phone, department, designation, joining_date, basic_salary)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setValues(ps, e);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setEmployeeId(rs.getInt(1));
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Employee e) throws SQLException {
        String sql = """
            UPDATE employees
            SET name=?, email=?, phone=?, department=?, designation=?,
                joining_date=?, basic_salary=?
            WHERE employee_id=?
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setValues(ps, e);
            ps.setInt(8, e.getEmployeeId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM employees WHERE employee_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Employee findById(int id) throws SQLException {
        String sql = "SELECT * FROM employees WHERE employee_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Employee> findAll() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY employee_id";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Employee> search(String keyword) throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = """
            SELECT * FROM employees
            WHERE name LIKE ? OR email LIKE ? OR department LIKE ?
               OR designation LIKE ?
            ORDER BY employee_id
            """;
        String k = "%" + keyword + "%";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private void setValues(PreparedStatement ps, Employee e) throws SQLException {
        ps.setString(1, e.getName());
        ps.setString(2, e.getEmail());
        ps.setString(3, e.getPhone());
        ps.setString(4, e.getDepartment());
        ps.setString(5, e.getDesignation());
        if (e.getJoiningDate() == null) ps.setNull(6, Types.DATE);
        else ps.setDate(6, Date.valueOf(e.getJoiningDate()));
        ps.setDouble(7, e.getBasicSalary());
    }

    private Employee map(ResultSet rs) throws SQLException {
        Date date = rs.getDate("joining_date");
        return new Employee(
                rs.getInt("employee_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("department"),
                rs.getString("designation"),
                date == null ? null : date.toLocalDate(),
                rs.getDouble("basic_salary")
        );
    }
}
