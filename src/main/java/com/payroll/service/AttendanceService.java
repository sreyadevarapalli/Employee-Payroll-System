package com.payroll.service;

import com.payroll.dao.AttendanceDAO;
import com.payroll.model.Attendance;
import java.sql.SQLException;
import java.util.List;

public class AttendanceService {
    private final AttendanceDAO dao = new AttendanceDAO();

    public int add(Attendance a) throws SQLException {
        validate(a);
        return dao.add(a);
    }

    public boolean update(Attendance a) throws SQLException {
        validate(a);
        return dao.update(a);
    }

    public boolean delete(int id) throws SQLException {
        return dao.delete(id);
    }

    public List<Attendance> findAll() throws SQLException {
        return dao.findAll();
    }

    public List<Attendance> findByEmployee(int employeeId) throws SQLException {
        return dao.findByEmployee(employeeId);
    }

    private void validate(Attendance a) {
        if (a.getEmployeeId() <= 0 || a.getAttendanceDate() == null)
            throw new IllegalArgumentException("Employee and attendance date are required.");
        if (a.getStatus() == null || a.getStatus().isBlank())
            throw new IllegalArgumentException("Attendance status is required.");
    }
}
