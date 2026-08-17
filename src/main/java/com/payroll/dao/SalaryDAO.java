package com.payroll.dao;

import com.payroll.config.DatabaseConnection;
import com.payroll.model.Salary;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalaryDAO {

    public int addOrUpdate(Salary s) throws SQLException {
        String sql = """
            INSERT INTO salary
            (employee_id, month, year, basic_salary, allowances, overtime, deductions, net_salary)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                basic_salary=VALUES(basic_salary),
                allowances=VALUES(allowances),
                overtime=VALUES(overtime),
                deductions=VALUES(deductions),
                net_salary=VALUES(net_salary)
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setValues(ps, s);
            ps.executeUpdate();

            Salary existing = findByEmployeeMonth(s.getEmployeeId(), s.getMonth(), s.getYear());
            if (existing != null) {
                s.setSalaryId(existing.getSalaryId());
                return existing.getSalaryId();
            }
        }
        return 0;
    }

    public boolean update(Salary s) throws SQLException {
        String sql = """
            UPDATE salary
            SET employee_id=?, month=?, year=?, basic_salary=?,
                allowances=?, overtime=?, deductions=?, net_salary=?
            WHERE salary_id=?
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setValues(ps, s);
            ps.setInt(9, s.getSalaryId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM salary WHERE salary_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Salary findByEmployeeMonth(int employeeId, int month, int year) throws SQLException {
        String sql = "SELECT * FROM salary WHERE employee_id=? AND month=? AND year=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Salary> findAll() throws SQLException {
        List<Salary> list = new ArrayList<>();
        String sql = "SELECT * FROM salary ORDER BY year DESC, month DESC, salary_id DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Salary> findByMonthYear(int month, int year) throws SQLException {
        List<Salary> list = new ArrayList<>();
        String sql = """
            SELECT * FROM salary
            WHERE month=? AND year=?
            ORDER BY employee_id
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private void setValues(PreparedStatement ps, Salary s) throws SQLException {
        ps.setInt(1, s.getEmployeeId());
        ps.setInt(2, s.getMonth());
        ps.setInt(3, s.getYear());
        ps.setDouble(4, s.getBasicSalary());
        ps.setDouble(5, s.getAllowances());
        ps.setDouble(6, s.getOvertime());
        ps.setDouble(7, s.getDeductions());
        ps.setDouble(8, s.getNetSalary());
    }

    private Salary map(ResultSet rs) throws SQLException {
        return new Salary(
                rs.getInt("salary_id"),
                rs.getInt("employee_id"),
                rs.getInt("month"),
                rs.getInt("year"),
                rs.getDouble("basic_salary"),
                rs.getDouble("allowances"),
                rs.getDouble("overtime"),
                rs.getDouble("deductions"),
                rs.getDouble("net_salary")
        );
    }
}
