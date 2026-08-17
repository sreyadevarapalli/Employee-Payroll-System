package com.payroll.ui;

import com.payroll.model.Employee;
import com.payroll.service.EmployeeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EmployeePanel extends JPanel {
    private final EmployeeService service = new EmployeeService();

    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField departmentField = new JTextField();
    private final JTextField designationField = new JTextField();
    private final JTextField joiningDateField = new JTextField();
    private final JTextField salaryField = new JTextField();
    private final JTextField searchField = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Phone", "Department", "Designation", "Joining Date", "Basic Salary"}, 0);
    private final JTable table = new JTable(model);

    public EmployeePanel() {
        setLayout(new BorderLayout(10, 10));
        idField.setEditable(false);

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        addField(form, "Employee ID", idField);
        addField(form, "Name", nameField);
        addField(form, "Email", emailField);
        addField(form, "Phone", phoneField);
        addField(form, "Department", departmentField);
        addField(form, "Designation", designationField);
        addField(form, "Joining Date (YYYY-MM-DD)", joiningDateField);
        addField(form, "Basic Salary", salaryField);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");
        JButton refresh = new JButton("Refresh");
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear); buttons.add(refresh);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel search = new JPanel(new BorderLayout(8, 8));
        search.add(new JLabel("Search:"), BorderLayout.WEST);
        search.add(searchField, BorderLayout.CENTER);
        JButton searchButton = new JButton("Search");
        search.add(searchButton, BorderLayout.EAST);
        top.add(search, BorderLayout.NORTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> save());
        update.addActionListener(e -> update());
        delete.addActionListener(e -> delete());
        clear.addActionListener(e -> clear());
        refresh.addActionListener(e -> load());
        searchButton.addActionListener(e -> search());
        searchField.addActionListener(e -> search());

        table.getSelectionModel().addListSelectionListener(e -> fillFromTable());

        load();
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private Employee readForm() {
        try {
            LocalDate date = joiningDateField.getText().isBlank()
                    ? null : LocalDate.parse(joiningDateField.getText().trim());
            return new Employee(
                    parseId(),
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    phoneField.getText().trim(),
                    departmentField.getText().trim(),
                    designationField.getText().trim(),
                    date,
                    Double.parseDouble(salaryField.getText().trim())
            );
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Joining date must be YYYY-MM-DD.");
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Basic salary must be a number.");
        }
    }

    private int parseId() {
        return idField.getText().isBlank() ? 0 : Integer.parseInt(idField.getText());
    }

    private void save() {
        try {
            Employee e = readForm();
            service.add(e);
            JOptionPane.showMessageDialog(this, "Employee added successfully.");
            clear(); load();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void update() {
        try {
            Employee e = readForm();
            if (e.getEmployeeId() <= 0) throw new IllegalArgumentException("Select an employee first.");
            service.update(e);
            JOptionPane.showMessageDialog(this, "Employee updated successfully.");
            clear(); load();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void delete() {
        try {
            int id = parseId();
            if (id <= 0) throw new IllegalArgumentException("Select an employee first.");
            if (JOptionPane.showConfirmDialog(this, "Delete employee " + id + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                service.delete(id);
                clear(); load();
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void load() {
        try {
            model.setRowCount(0);
            for (Employee e : service.findAll()) addRow(e);
        } catch (Exception ex) { showError(ex); }
    }

    private void search() {
        try {
            model.setRowCount(0);
            for (Employee e : service.search(searchField.getText().trim())) addRow(e);
        } catch (Exception ex) { showError(ex); }
    }

    private void addRow(Employee e) {
        model.addRow(new Object[]{
                e.getEmployeeId(), e.getName(), e.getEmail(), e.getPhone(),
                e.getDepartment(), e.getDesignation(), e.getJoiningDate(), e.getBasicSalary()
        });
    }

    private void fillFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        idField.setText(String.valueOf(model.getValueAt(row, 0)));
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        emailField.setText(String.valueOf(model.getValueAt(row, 2)));
        phoneField.setText(String.valueOf(model.getValueAt(row, 3)));
        departmentField.setText(String.valueOf(model.getValueAt(row, 4)));
        designationField.setText(String.valueOf(model.getValueAt(row, 5)));
        joiningDateField.setText(String.valueOf(model.getValueAt(row, 6)));
        salaryField.setText(String.valueOf(model.getValueAt(row, 7)));
    }

    private void clear() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        departmentField.setText("");
        designationField.setText("");
        joiningDateField.setText("");
        salaryField.setText("");
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
