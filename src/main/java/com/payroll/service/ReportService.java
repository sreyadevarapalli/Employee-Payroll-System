package com.payroll.service;

import com.payroll.config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    public List<Map<String, Object>> monthlyPayroll(int month, int year) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = """
            SELECT e.employee_id, e.name, e.department, e.designation,
                   s.basic_salary, s.allowances, s.overtime,
                   s.deductions, s.net_salary
            FROM employees e
            JOIN salary s ON e.employee_id = s.employee_id
            WHERE s.month=? AND s.year=?
            ORDER BY e.employee_id
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("employee_id", rs.getInt("employee_id"));
                    row.put("name", rs.getString("name"));
                    row.put("department", rs.getString("department"));
                    row.put("designation", rs.getString("designation"));
                    row.put("basic_salary", rs.getDouble("basic_salary"));
                    row.put("allowances", rs.getDouble("allowances"));
                    row.put("overtime", rs.getDouble("overtime"));
                    row.put("deductions", rs.getDouble("deductions"));
                    row.put("net_salary", rs.getDouble("net_salary"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public Map<String, Integer> attendanceSummary(int month, int year) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = """
            SELECT status, COUNT(*) AS total
            FROM attendance
            WHERE MONTH(attendance_date)=? AND YEAR(attendance_date)=?
            GROUP BY status
            ORDER BY status
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.put(rs.getString("status"), rs.getInt("total"));
            }
        }
        return result;
    }

    public double totalPayroll(int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(net_salary),0) FROM salary WHERE month=? AND year=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        }
    }
}
