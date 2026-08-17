package com.payroll.ui;

import com.payroll.service.ReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class ReportPanel extends JPanel {
    private final ReportService service = new ReportService();

    private final JTextField monthField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JLabel totalLabel = new JLabel("Total Payroll: ₹ 0.00");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Employee ID", "Name", "Department", "Designation",
                    "Basic", "Allowances", "Overtime", "Deductions", "Net Salary"}, 0);
    private final JTable table = new JTable(model);

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Month:"));
        filters.add(monthField);
        monthField.setPreferredSize(new Dimension(80, 28));
        filters.add(new JLabel("Year:"));
        filters.add(yearField);
        yearField.setPreferredSize(new Dimension(100, 28));

        JButton generate = new JButton("Generate Monthly Report");
        filters.add(generate);
        filters.add(totalLabel);

        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        generate.addActionListener(e -> generate());
    }

    private void generate() {
        try {
            int month = Integer.parseInt(monthField.getText().trim());
            int year = Integer.parseInt(yearField.getText().trim());

            model.setRowCount(0);
            for (Map<String, Object> row : service.monthlyPayroll(month, year)) {
                model.addRow(new Object[]{
                        row.get("employee_id"), row.get("name"), row.get("department"),
                        row.get("designation"), row.get("basic_salary"), row.get("allowances"),
                        row.get("overtime"), row.get("deductions"), row.get("net_salary")
                });
            }

            double total = service.totalPayroll(month, year);
            totalLabel.setText(String.format("Total Payroll: ₹ %.2f", total));

            Map<String, Integer> attendance = service.attendanceSummary(month, year);
            System.out.println("Attendance summary: " + attendance);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
