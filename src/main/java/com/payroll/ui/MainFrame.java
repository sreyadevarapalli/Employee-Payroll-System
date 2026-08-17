package com.payroll.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Employee Payroll Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Employee Payroll Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Employees", new EmployeePanel());
        tabs.addTab("Attendance", new AttendancePanel());
        tabs.addTab("Salary", new SalaryPanel());
        tabs.addTab("Payslips", new PayslipPanel());
        tabs.addTab("Reports", new ReportPanel());

        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}
