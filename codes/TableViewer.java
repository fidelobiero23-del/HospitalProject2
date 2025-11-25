package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.Vector;

public class TableViewer {
    // FIX: Ensure table name is plural
    private static final String[]  TABLE_NAMES  = {"Patients", "Visits", "Diagnoses", "Treatments"};

    /**
     * Displays a window containing the four database tables, either empty or filled.
     */
    public static void showTables(boolean isFilled) {
        String title = isFilled ?
                "Loaded Database Tables (Data Imported)" : "Empty Database Schema (Ready for Data)";
        System.out.println("\n--- Displaying " + title + " ---");
        JFrame mainFrame = new JFrame(title);
        mainFrame.setLayout(new GridLayout(2, 2, 10, 10));
        mainFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) throw new RuntimeException("Database connection failed.");
            for (String tableName : TABLE_NAMES) {
                JPanel tablePanel = createTablePanel(conn, tableName, isFilled);
                mainFrame.add(tablePanel);
            }
            mainFrame.pack();
            mainFrame.setSize(950, 600);
            mainFrame.setLocationRelativeTo(null);
            mainFrame.setVisible(true);

            // MODIFICATION: Only show a blocking dialog when displaying the EMPTY schema.
            // For filled tables, we display them and then immediately return.
            if (!isFilled) {
                String dialogMessage = "The empty database schema is displayed above.\n\nClick OK to proceed to data import.";
                JOptionPane.showMessageDialog(mainFrame,
                        dialogMessage,
                        "Schema Ready",
                        JOptionPane.INFORMATION_MESSAGE);
                mainFrame.dispose();
            }
            // If isFilled is true, the frame stays open and the method returns,
            // allowing the AnalysisRunner to proceed.

        } catch (Exception e) {
            System.err.println("  ❌   Error displaying tables: " + e.getMessage());
            JOptionPane.showMessageDialog(null, "Error displaying tables: " + e.getMessage(), "Schema/Data Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JPanel createTablePanel(Connection conn, String tableName, boolean isFilled) throws Exception {
        Statement stmt = conn.createStatement();
        String sql = isFilled ?
                "SELECT * FROM " + tableName + " LIMIT 100" : "SELECT * FROM " + tableName + " LIMIT 0";
        ResultSet rs = stmt.executeQuery(sql);
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        Vector<String> columnNames = new Vector<>();
        for (int i = 1; i <= columnCount; i++) {
            columnNames.add(metaData.getColumnName(i) + " (" + metaData.getColumnTypeName(i) + ")");
        }

        Vector<Vector<Object>> data = new Vector<>();
        if (isFilled) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>(columnCount);
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getObject(i));
                }
                data.add(row);
            }
        }

        DefaultTableModel model = new DefaultTableModel(data, columnNames);
        JTable table = new JTable(model);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 10));
        table.setRowHeight(20);

        JPanel panel = new JPanel(new BorderLayout());
        String panelTitle = isFilled ? tableName + " (Showing First " + data.size() + " Rows)" : tableName + " Table (Empty)";
        panel.setBorder(BorderFactory.createTitledBorder(panelTitle));
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        rs.close();
        stmt.close();
        return panel;
    }
}