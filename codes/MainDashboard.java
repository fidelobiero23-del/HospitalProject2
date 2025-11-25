package org.example;

import javax.swing.SwingUtilities;

public class MainDashboard {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AnalysisRunner.startApplication();
        });
    }
}