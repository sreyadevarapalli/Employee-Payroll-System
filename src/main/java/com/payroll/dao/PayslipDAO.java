package com.payroll.dao;

import com.payroll.config.DatabaseConnection;
import com.payroll.model.Payslip;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PayslipDAO {

    public int addOrUpdate(Payslip p) throws SQLException {
        String sql = """
            INSERT INTO payslips (employee_id, month, year, net_salary)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                net_salary=VALUES(net_salary),
                generated_date=CURRENT_TIMESTAMP
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getEmployeeId());
            ps.setInt(2, p.getMonth());
            ps.setInt(3, p.getYear());
            ps.setDouble(4, p.getNetSalary());
            ps.executeUpdate();

            Payslip existing = findByEmployeeMonth(p.getEmployeeId(), p.getMonth(), p.getYear());
            if (existing != null) {
                p.setPayslipId(existing.getPayslipId());
                p.setGeneratedDate(existing.getGeneratedDate());
                return existing.getPayslipId();
            }
        }
        return 0;
    }

    public Payslip findByEmployeeMonth(int employeeId, int month, int year) throws SQLException {
        String sql = "SELECT * FROM payslips WHERE employee_id=? AND month=? AND year=?";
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

    public List<Payslip> findAll() throws SQLException {
        List<Payslip> list = new ArrayList<>();
        String sql = "SELECT * FROM payslips ORDER BY generated_date DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Payslip map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("generated_date");
        return new Payslip(
                rs.getInt("payslip_id"),
                rs.getInt("employee_id"),
                rs.getInt("month"),
                rs.getInt("year"),
                rs.getDouble("net_salary"),
                ts == null ? null : ts.toLocalDateTime()
        );
    }
}
