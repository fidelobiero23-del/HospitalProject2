package org.example;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import java.util.List;

public class DataImporter {

    private static final List<String> CSV_FILENAMES = List.of(
            "patients.csv", "visits.csv", "diagnoses.csv", "treatments.csv"
    );

    private static final List<String> TABLE_NAMES = List.of(
            "Patients", "Visits", "Diagnoses", "Treatments"
    );

    public static boolean promptAndImportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select the FOLDER containing the 4 CSV files");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int result = fileChooser.showOpenDialog(null);

        File selectedDirectory = null;

        if (result == JFileChooser.APPROVE_OPTION) {
            selectedDirectory = fileChooser.getSelectedFile();
        } else {
            JOptionPane.showMessageDialog(null, "Data import cancelled by user.", "Import Cancelled", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }

        if (selectedDirectory != null) {
            return importData(selectedDirectory);
        }
        return false;
    }

    private static boolean importData(File dataDir) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            System.out.println("\nStarting data import...");

            // Clear existing data (safe delete)
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("DELETE FROM Treatments");
                stmt.execute("DELETE FROM Diagnoses");
                stmt.execute("DELETE FROM Visits");
                stmt.execute("DELETE FROM Patients");
            } catch (Exception ignored) {}

            for (int i = 0; i < CSV_FILENAMES.size(); i++) {
                String fileName = CSV_FILENAMES.get(i);
                String tableName = TABLE_NAMES.get(i);
                File csvFile = new File(dataDir, fileName);

                if (!csvFile.exists()) {
                    JOptionPane.showMessageDialog(null, "Missing file: " + fileName + ". Aborting import.", "Import Error", JOptionPane.ERROR_MESSAGE);
                    conn.rollback();
                    return false;
                }
                System.out.printf("Importing %s into %s...\n", fileName, tableName);
                importCsvToTable(conn, csvFile, tableName);
            }

            conn.commit(); // Commit transaction
            JOptionPane.showMessageDialog(null, "Data imported successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            // Show the newly imported tables
            TableViewer.showTables(true);

            return true;
        } catch (Exception e) {
            System.err.println("  ❌   Data Import Failed: " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback failed: " + rollbackEx.getMessage());
            }
            JOptionPane.showMessageDialog(null, "Data Import Failed: " + e.getMessage(), "Import Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static void importCsvToTable(Connection conn, File csvFile, String tableName) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String headerLine = br.readLine();
            if (headerLine == null || headerLine.isEmpty()) {
                throw new IOException("CSV file is empty: " + csvFile.getName());
            }

            String[] csvColumns = headerLine.split(",");
            String dbColumnList;

            // FIX: Hard-code column mapping for Diagnoses table to map 'condition' (CSV) to 'condition_name' (DB)
            if ("Diagnoses".equals(tableName)) {
                dbColumnList = "`diagnosis_id`, `visit_id`, `condition_name`, `severity`";

                if (csvColumns.length != 4) {
                    throw new IOException("Diagnoses CSV has an unexpected number of columns. Expected 4, found " + csvColumns.length);
                }
            } else {
                StringBuilder backtickedColumns = new StringBuilder();
                for (int i = 0; i < csvColumns.length; i++) {
                    backtickedColumns.append('`').append(csvColumns[i].trim()).append('`');
                    if (i < csvColumns.length - 1) {
                        backtickedColumns.append(", ");
                    }
                }
                dbColumnList = backtickedColumns.toString();
            }

            String questionMarks = "?".repeat(csvColumns.length);
            questionMarks = questionMarks.replaceAll(".(?!$)", "$0, ");

            // tableName is now correctly "Treatments" when running the last file
            String insertSql = String.format("INSERT INTO %s (%s) VALUES (%s)", tableName, dbColumnList, questionMarks);
            int rowsAffected = 0;

            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    String[] data = line.split(",", -1);

                    if (data.length != csvColumns.length) {
                        System.err.printf("Skipping row with mismatching column count in %s: %s\n", csvFile.getName(), line);
                        continue;
                    }

                    for (int i = 0; i < data.length; i++) {
                        pstmt.setString(i + 1, data[i].trim());
                    }
                    pstmt.addBatch();
                    rowsAffected++;
                }
                pstmt.executeBatch();
                System.out.printf("Successfully inserted %d rows into %s.\n", rowsAffected, tableName);
            }
        }
    }
}