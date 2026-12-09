package edu.college.sms.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConfig {
    private final String url;
    private final String username;
    private final String password;

    public DatabaseConfig(String url, String username, String password) {
        this.url = requireText(url, "Database URL");
        this.username = requireText(username, "Database username");
        this.password = password == null ? "" : password;
    }

    public static DatabaseConfig fromEnvironment() {
        return new DatabaseConfig(
                environmentOrDefault("SMS_DB_URL",
                        "jdbc:mysql://localhost:3306/student_management?serverTimezone=UTC"),
                environmentOrDefault("SMS_DB_USER", "root"),
                System.getenv().getOrDefault("SMS_DB_PASSWORD", "")
        );
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private static String environmentOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value.trim();
    }
}
