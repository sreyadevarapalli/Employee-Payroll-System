package com.payroll.ui;

import com.payroll.dao.EmployeeDAO;
import com.payroll.dao.PayslipDAO;
import com.payroll.model.Employee;
import com.payroll.model.Payslip;
import com.payroll.model.Salary;
import com.payroll.pdf.PayslipGenerator;
import com.payroll.service.SalaryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PayslipPanel extends JPanel {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final SalaryService salaryService = new SalaryService();
    private final PayslipDAO payslipDAO = new PayslipDAO();
    private final PayslipGenerator generator = new PayslipGenerator();

    private final JTextField employeeIdField = new JTextField();
    private final JTextField monthField = new JTextField();
    private final JTextField yearField = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Payslip ID", "Employee ID", "Month", "Year", "Net Salary", "Generated Date"}, 0);
    private final JTable table = new JTable(model);

    public PayslipPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(1, 6, 8, 8));
        form.add(new JLabel("Employee ID"));
        form.add(employeeIdField);
        form.add(new JLabel("Month"));
        form.add(monthField);
        form.add(new JLabel("Year"));
        form.add(yearField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton generate = new JButton("Generate PDF Payslip");
        JButton refresh = new JButton("Refresh");
        buttons.add(generate);
        buttons.add(refresh);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        generate.addActionListener(e -> generate());
        refresh.addActionListener(e -> load());

        load();
    }

    private void generate() {
        try {
            int employeeId = Integer.parseInt(employeeIdField.getText().trim());
            int month = Integer.parseInt(monthField.getText().trim());
            int year = Integer.parseInt(yearField.getText().trim());

            Employee employee = employeeDAO.findById(employeeId);
            if (employee == null) throw new IllegalArgumentException("Employee not found.");

            Salary salary = salaryService.findByEmployeeMonth(employeeId, month, year);
            if (salary == null)
                throw new IllegalArgumentException("Salary record not found for this employee/month.");

            Payslip payslip = new Payslip(0, employeeId, month, year, salary.getNetSalary(), null);
            payslipDAO.addOrUpdate(payslip);

            String path = generator.generate(employee, salary);
            JOptionPane.showMessageDialog(this, "Payslip generated:\n" + path);
            load();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void load() {
        try {
            model.setRowCount(0);
            for (Payslip p : payslipDAO.findAll()) {
                model.addRow(new Object[]{p.getPayslipId(), p.getEmployeeId(), p.getMonth(),
                        p.getYear(), p.getNetSalary(), p.getGeneratedDate()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
