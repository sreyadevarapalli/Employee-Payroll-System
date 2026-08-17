package com.payroll.ui;

import com.payroll.model.Attendance;
import com.payroll.service.AttendanceService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class AttendancePanel extends JPanel {
    private final AttendanceService service = new AttendanceService();

    private final JTextField idField = new JTextField();
    private final JTextField employeeIdField = new JTextField();
    private final JTextField dateField = new JTextField();
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LEAVE", "HALF_DAY"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Attendance ID", "Employee ID", "Date", "Status"}, 0);
    private final JTable table = new JTable(model);

    public AttendancePanel() {
        setLayout(new BorderLayout(10, 10));
        idField.setEditable(false);

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        addField(form, "Attendance ID", idField);
        addField(form, "Employee ID", employeeIdField);
        addField(form, "Date (YYYY-MM-DD)", dateField);
        form.add(new JLabel("Status"));
        form.add(statusBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");
        JButton clear = new JButton("Clear");
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(refresh); buttons.add(clear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> save());
        update.addActionListener(e -> update());
        delete.addActionListener(e -> delete());
        refresh.addActionListener(e -> load());
        clear.addActionListener(e -> clear());
        table.getSelectionModel().addListSelectionListener(e -> fillFromTable());

        load();
    }

    private void addField(JPanel p, String label, JTextField f) {
        p.add(new JLabel(label)); p.add(f);
    }

    private Attendance readForm() {
        return new Attendance(
                parse(idField),
                Integer.parseInt(employeeIdField.getText().trim()),
                LocalDate.parse(dateField.getText().trim()),
                String.valueOf(statusBox.getSelectedItem())
        );
    }

    private int parse(JTextField f) {
        return f.getText().isBlank() ? 0 : Integer.parseInt(f.getText().trim());
    }

    private void save() {
        try {
            service.add(readForm());
            JOptionPane.showMessageDialog(this, "Attendance added.");
            clear(); load();
        } catch (Exception ex) { error(ex); }
    }

    private void update() {
        try {
            Attendance a = readForm();
            if (a.getAttendanceId() <= 0) throw new IllegalArgumentException("Select a record first.");
            service.update(a);
            JOptionPane.showMessageDialog(this, "Attendance updated.");
            clear(); load();
        } catch (Exception ex) { error(ex); }
    }

    private void delete() {
        try {
            int id = parse(idField);
            if (id <= 0) throw new IllegalArgumentException("Select a record first.");
            service.delete(id);
            clear(); load();
        } catch (Exception ex) { error(ex); }
    }

    private void load() {
        try {
            model.setRowCount(0);
            for (Attendance a : service.findAll()) {
                model.addRow(new Object[]{a.getAttendanceId(), a.getEmployeeId(),
                        a.getAttendanceDate(), a.getStatus()});
            }
        } catch (Exception ex) { error(ex); }
    }

    private void fillFromTable() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        idField.setText(String.valueOf(model.getValueAt(r, 0)));
        employeeIdField.setText(String.valueOf(model.getValueAt(r, 1)));
        dateField.setText(String.valueOf(model.getValueAt(r, 2)));
        statusBox.setSelectedItem(String.valueOf(model.getValueAt(r, 3)));
    }

    private void clear() {
        idField.setText("");
        employeeIdField.setText("");
        dateField.setText("");
        statusBox.setSelectedIndex(0);
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
