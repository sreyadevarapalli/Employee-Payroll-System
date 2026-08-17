package com.payroll.dao;

import com.payroll.config.DatabaseConnection;
import com.payroll.model.Attendance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public int add(Attendance a) throws SQLException {
        String sql = """
            INSERT INTO attendance (employee_id, attendance_date, status)
            VALUES (?, ?, ?)
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getEmployeeId());
            ps.setDate(2, Date.valueOf(a.getAttendanceDate()));
            ps.setString(3, a.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setAttendanceId(rs.getInt(1));
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Attendance a) throws SQLException {
        String sql = """
            UPDATE attendance
            SET employee_id=?, attendance_date=?, status=?
            WHERE attendance_id=?
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getEmployeeId());
            ps.setDate(2, Date.valueOf(a.getAttendanceDate()));
            ps.setString(3, a.getStatus());
            ps.setInt(4, a.getAttendanceId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM attendance WHERE attendance_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Attendance> findAll() throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance ORDER BY attendance_date DESC, attendance_id DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Attendance> findByEmployee(int employeeId) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = """
            SELECT * FROM attendance
            WHERE employee_id=?
            ORDER BY attendance_date DESC
            """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Attendance map(ResultSet rs) throws SQLException {
        return new Attendance(
                rs.getInt("attendance_id"),
                rs.getInt("employee_id"),
                rs.getDate("attendance_date").toLocalDate(),
                rs.getString("status")
        );
    }
}
