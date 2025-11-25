package org.example;

import javax.swing.*;
import java.sql.SQLException;

public class AnalysisRunner {

    public static void startApplication() {
        boolean dataPresent = false;
        try {
            DBConnection.connect();
            DBConnection.setupDatabase();

            dataPresent = DBConnection.isDataPresent();
            boolean proceedToAnalysis = dataPresent;

            if (dataPresent) {
                int choice = JOptionPane.showConfirmDialog(
                        null,
                        "Data is already present. Use existing data, or clear it and import new files?",
                        "Existing Data Found",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (choice == JOptionPane.YES_OPTION) {
                    TableViewer.showTables(true);
                } else if (choice == JOptionPane.NO_OPTION) {
                    DBConnection.clearAllData();
                    dataPresent = false;
                } else {
                    return;
                }
            }

            // Start Import Flow (If Data Is Not Present or Was Cleared)
            if (!dataPresent && !proceedToAnalysis) {

                TableViewer.showTables(false);

                JOptionPane.showMessageDialog(null,
                        "Please click OK and select the FOLDER containing the 4 required CSV files (patients.csv, visits.csv, diagnoses.csv, treatments.csv) for import.",
                        "Data Import Required",
                        JOptionPane.INFORMATION_MESSAGE);

                boolean importAttempted = DataImporter.promptAndImportData();

                // Re-check data presence after import attempt
                if(importAttempted) {
                    dataPresent = DBConnection.isDataPresent();
                }
            }

            if (dataPresent) {
                JOptionPane.showMessageDialog(null,
                        "Data is ready. The analysis will now proceed.",
                        "Analysis Start",
                        JOptionPane.INFORMATION_MESSAGE);

                runAnalysis();
            } else if (!proceedToAnalysis) {
                JOptionPane.showMessageDialog(null,
                        "Data was not available or imported successfully. Analysis cannot proceed.",
                        "Analysis Aborted",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Critical Database/Startup Error: " + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection();
        }
    }

    private static void runAnalysis() throws Exception {
        QueryDisplay.displayAllQueries();
        System.out.flush();

        SummaryGenerator.executeAllSummaries();
        System.out.println("\n--- Analysis Complete. All Six Summaries Displayed. ---");
    }
}