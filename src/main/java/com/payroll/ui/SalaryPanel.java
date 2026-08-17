package com.payroll.ui;

import com.payroll.dao.EmployeeDAO;
import com.payroll.model.Employee;
import com.payroll.model.Salary;
import com.payroll.service.SalaryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SalaryPanel extends JPanel {
    private final SalaryService service = new SalaryService();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private final JTextField idField = new JTextField();
    private final JTextField employeeIdField = new JTextField();
    private final JTextField monthField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JTextField basicField = new JTextField();
    private final JTextField allowancesField = new JTextField("0");
    private final JTextField overtimeField = new JTextField("0");
    private final JTextField deductionsField = new JTextField("0");
    private final JTextField netField = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Salary ID", "Employee ID", "Month", "Year", "Basic", "Allowances", "Overtime", "Deductions", "Net Salary"}, 0);
    private final JTable table = new JTable(model);

    public SalaryPanel() {
        setLayout(new BorderLayout(10, 10));
        idField.setEditable(false);
        basicField.setEditable(false);
        netField.setEditable(false);

        JPanel form = new JPanel(new GridLayout(3, 6, 8, 8));
        addField(form, "Salary ID", idField);
        addField(form, "Employee ID", employeeIdField);
        addField(form, "Month (1-12)", monthField);
        addField(form, "Year", yearField);
        addField(form, "Basic Salary", basicField);
        addField(form, "Allowances", allowancesField);
        addField(form, "Overtime", overtimeField);
        addField(form, "Deductions", deductionsField);
        addField(form, "Net Salary", netField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton calculate = new JButton("Calculate / Save");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");
        JButton clear = new JButton("Clear");
        buttons.add(calculate); buttons.add(update); buttons.add(delete); buttons.add(refresh); buttons.add(clear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        calculate.addActionListener(e -> save());
        update.addActionListener(e -> update());
        delete.addActionListener(e -> delete());
        refresh.addActionListener(e -> load());
        clear.addActionListener(e -> clear());

        employeeIdField.addActionListener(e -> loadEmployeeSalary());
        table.getSelectionModel().addListSelectionListener(e -> fillFromTable());

        load();
    }

    private void addField(JPanel p, String label, JTextField f) {
        p.add(new JLabel(label)); p.add(f);
    }

    private void loadEmployeeSalary() {
        try {
            Employee e = employeeDAO.findById(Integer.parseInt(employeeIdField.getText().trim()));
            if (e == null) throw new IllegalArgumentException("Employee not found.");
            basicField.setText(String.valueOf(e.getBasicSalary()));
            calculateNet();
        } catch (Exception ex) { error(ex); }
    }

    private void calculateNet() {
        double basic = Double.parseDouble(basicField.getText().trim());
        double allowances = Double.parseDouble(allowancesField.getText().trim());
        double overtime = Double.parseDouble(overtimeField.getText().trim());
        double deductions = Double.parseDouble(deductionsField.getText().trim());
        netField.setText(String.format("%.2f", basic + allowances + overtime - deductions));
    }

    private void save() {
        try {
            int employeeId = Integer.parseInt(employeeIdField.getText().trim());
            Employee employee = employeeDAO.findById(employeeId);
            if (employee == null) throw new IllegalArgumentException("Employee not found.");

            Salary salary = service.createSalary(
                    employee,
                    Integer.parseInt(monthField.getText().trim()),
                    Integer.parseInt(yearField.getText().trim()),
                    Double.parseDouble(allowancesField.getText().trim()),
                    Double.parseDouble(overtimeField.getText().trim()),
                    Double.parseDouble(deductionsField.getText().trim())
            );
            JOptionPane.showMessageDialog(this, "Salary saved. Net salary = ₹ " + salary.getNetSalary());
            clear(); load();
        } catch (Exception ex) { error(ex); }
    }

    private Salary readTableSalary() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalArgumentException("Select a salary record first.");
        return new Salary(
                Integer.parseInt(String.valueOf(model.getValueAt(r, 0))),
                Integer.parseInt(String.valueOf(model.getValueAt(r, 1))),
                Integer.parseInt(String.valueOf(model.getValueAt(r, 2))),
                Integer.parseInt(String.valueOf(model.getValueAt(r, 3))),
                Double.parseDouble(String.valueOf(model.getValueAt(r, 4))),
                Double.parseDouble(String.valueOf(model.getValueAt(r, 5))),
                Double.parseDouble(String.valueOf(model.getValueAt(r, 6))),
                Double.parseDouble(String.valueOf(model.getValueAt(r, 7))),
                Double.parseDouble(String.valueOf(model.getValueAt(r, 8)))
        );
    }

    private void update() {
        try {
            Salary s = readFormAsSalary();
            service.update(s);
            JOptionPane.showMessageDialog(this, "Salary updated.");
            clear(); load();
        } catch (Exception ex) { error(ex); }
    }

    private Salary readFormAsSalary() {
        return new Salary(
                Integer.parseInt(idField.getText().trim()),
                Integer.parseInt(employeeIdField.getText().trim()),
                Integer.parseInt(monthField.getText().trim()),
                Integer.parseInt(yearField.getText().trim()),
                Double.parseDouble(basicField.getText().trim()),
                Double.parseDouble(allowancesField.getText().trim()),
                Double.parseDouble(overtimeField.getText().trim()),
                Double.parseDouble(deductionsField.getText().trim()),
                Double.parseDouble(netField.getText().trim())
        );
    }

    private void delete() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            service.delete(id);
            clear(); load();
        } catch (Exception ex) { error(ex); }
    }

    private void load() {
        try {
            model.setRowCount(0);
            List<Salary> salaries = service.findAll();
            for (Salary s : salaries) {
                model.addRow(new Object[]{s.getSalaryId(), s.getEmployeeId(), s.getMonth(), s.getYear(),
                        s.getBasicSalary(), s.getAllowances(), s.getOvertime(), s.getDeductions(), s.getNetSalary()});
            }
        } catch (Exception ex) { error(ex); }
    }

    private void fillFromTable() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        idField.setText(String.valueOf(model.getValueAt(r, 0)));
        employeeIdField.setText(String.valueOf(model.getValueAt(r, 1)));
        monthField.setText(String.valueOf(model.getValueAt(r, 2)));
        yearField.setText(String.valueOf(model.getValueAt(r, 3)));
        basicField.setText(String.valueOf(model.getValueAt(r, 4)));
        allowancesField.setText(String.valueOf(model.getValueAt(r, 5)));
        overtimeField.setText(String.valueOf(model.getValueAt(r, 6)));
        deductionsField.setText(String.valueOf(model.getValueAt(r, 7)));
        netField.setText(String.valueOf(model.getValueAt(r, 8)));
    }

    private void clear() {
        idField.setText(""); employeeIdField.setText(""); monthField.setText(""); yearField.setText("");
        basicField.setText(""); allowancesField.setText("0"); overtimeField.setText("0");
        deductionsField.setText("0"); netField.setText("");
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
