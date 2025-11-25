package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hospital_database";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";
    private static Connection connection = null;

    public static void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("Connecting to database...");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connection successful!");
            } catch (ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "MySQL Driver not found.", "Database Error", JOptionPane.ERROR_MESSAGE);
                throw new SQLException("MySQL Driver not found: " + e.getMessage());
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Failed to connect to MySQL. Check URL, User, and Password.\nError: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                throw e;
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connect();
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean isDataPresent() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Patients")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error checking data presence. Assuming no data: " + e.getMessage());
        }
        return false;
    }

    public static void clearAllData() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            System.out.println("Clearing all data from tables...");
            stmt.execute("DELETE FROM Treatments");
            stmt.execute("DELETE FROM Diagnoses");
            stmt.execute("DELETE FROM Visits");
            stmt.execute("DELETE FROM Patients");
            System.out.println("Data cleared successfully.");
        } catch (SQLException e) {
            System.err.println("  ❌   Error clearing data: " + e.getMessage());
            throw e;
        }
    }

    public static void setupDatabase() throws SQLException {
        System.out.println("Checking database schema setup...");

        String[] createTableSql = {
                "CREATE TABLE IF NOT EXISTS Patients (" +
                        "patient_id VARCHAR(50) PRIMARY KEY, " +
                        "first_name VARCHAR(50), " +
                        "last_name VARCHAR(50), " +
                        "age INT, " +
                        "gender VARCHAR(10), " +
                        "city VARCHAR(50)" +
                        ");",

                "CREATE TABLE IF NOT EXISTS Visits (" +
                        "visit_id VARCHAR(50) PRIMARY KEY, " +
                        "patient_id VARCHAR(50), " +
                        "doctor VARCHAR(100), " +
                        "visit_date DATE, " +
                        "reason VARCHAR(100), " +
                        "FOREIGN KEY (patient_id) REFERENCES Patients(patient_id)" +
                        ");",

                "CREATE TABLE IF NOT EXISTS Diagnoses (" +
                        "diagnosis_id VARCHAR(50) PRIMARY KEY, " +
                        "visit_id VARCHAR(50), " +
                        "condition_name VARCHAR(100), " +
                        "`severity` VARCHAR(50), " +
                        "FOREIGN KEY (visit_id) REFERENCES Visits(visit_id)" +
                        ");",

                "CREATE TABLE IF NOT EXISTS Treatments (" +
                        "treatment_id VARCHAR(50) PRIMARY KEY, " +
                        "diagnosis_id VARCHAR(50), " +
                        "medication VARCHAR(100), " +
                        "dosage VARCHAR(50), " +
                        "duration VARCHAR(50), " +
                        "FOREIGN KEY (diagnosis_id) REFERENCES Diagnoses(diagnosis_id)" +
                        ");"
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String sql : createTableSql) {
                stmt.execute(sql);
            }
            System.out.println("Database tables ensured.");
        } catch (SQLException e) {
            System.err.println("  ❌   Error setting up database tables: " + e.getMessage());
            throw e;
        }
    }
}