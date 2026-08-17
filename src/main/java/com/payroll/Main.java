package com.payroll;

import com.payroll.config.DatabaseConnection;
import com.payroll.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConnection.testConnection();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Database connection failed.\n\n" + ex.getMessage()
                            + "\n\nCheck MySQL and DatabaseConnection.java.",
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
