package com.payroll.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/employee_payroll?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "sreya@1124";

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        String url = getEnvOrDefault("PAYROLL_DB_URL", DEFAULT_URL);
        String user = getEnvOrDefault("PAYROLL_DB_USER", DEFAULT_USER);
        String password = getEnvOrDefault("PAYROLL_DB_PASSWORD", DEFAULT_PASSWORD);

        return DriverManager.getConnection(url, user, password);
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static void testConnection() throws SQLException {
        try (Connection connection = getConnection()) {
            System.out.println("Database connected successfully!");
            System.out.println("Database: " + connection.getCatalog());
        }
    }
}
