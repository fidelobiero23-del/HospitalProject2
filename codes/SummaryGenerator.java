package org.example;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummaryGenerator {

    public static void executeAllSummaries() {
        try {
            generateVisitsSummary();          // Q1 & Q2 & Histogram
            generateConditionsSummary();      // Q3 & Bar Chart
            generateSeveritySummary();        // Q4 & Pie Chart
            generateTotalTreatmentsSummary(); // Q5 (Shifted to Y=700)
            generateMedicationsSummary();     // Q6 (Shifted to Y=700)

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error running analysis summaries: " + e.getMessage(), "Summary Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // --- Q1, Q2, & Histogram: Visits Per Patient, Average Visits per Age Group, & Age Distribution ---
    private static void generateVisitsSummary() throws Exception {
        Map<String, Integer> groupVisitsSum = new HashMap<>();
        Map<String, Integer> groupPatientCount = new HashMap<>();
        List<Integer> patientAges = new ArrayList<>(); // To store ages for Histogram
        int totalPatients = 0;
        int maxVisitCount = 0;
        String patientWithMaxVisits = "N/A";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SqlQueryRepository.Q1_VISITS_PER_PATIENT_COUNT)) {

            while (rs.next()) {
                String patientId = rs.getString("patient_id");
                int age = rs.getInt("age");
                int visitCount = rs.getInt("visit_count");

                // Data for Histogram
                patientAges.add(age);

                String ageGroup = getAgeGroup(age);

                groupVisitsSum.put(ageGroup, groupVisitsSum.getOrDefault(ageGroup, 0) + visitCount);
                groupPatientCount.put(ageGroup, groupPatientCount.getOrDefault(ageGroup, 0) + 1);

                totalPatients++;
                if (visitCount > maxVisitCount) {
                    maxVisitCount = visitCount;
                    patientWithMaxVisits = patientId;
                }
            }
        }

        StringBuilder summaryQ2 = new StringBuilder("SUMMARY (Q2) - Average Visits per Age Group:\n");
        String topGroup = "N/A";
        double maxAvg = 0;

        for (Map.Entry<String, Integer> entry : groupVisitsSum.entrySet()) {
            String group = entry.getKey();
            double avgVisits = groupPatientCount.get(group) > 0 ? (double) entry.getValue() / groupPatientCount.get(group) : 0.0;
            summaryQ2.append(String.format("- %s: %.2f Avg Visits (%d patients)\n",
                    group, avgVisits, groupPatientCount.get(group)));

            if (avgVisits > maxAvg) {
                maxAvg = avgVisits;
                topGroup = group;
            }
        }

        String summaryQ1_Q2 = String.format(
                "SUMMARY (Q1 & Q2):\nTotal Patients Counted: %d\nPatient with Max Visits (%d): %s\n\n%sMost Active Group: %s (%.2f Avg)",
                totalPatients, maxVisitCount, patientWithMaxVisits, summaryQ2, topGroup, maxAvg);

        // Display Summary Text
        ResultSummaryDisplay.displaySummaryWindow("Summary: Visits & Average (Q1, Q2)", summaryQ1_Q2, 0, 0, JFrame.DISPOSE_ON_CLOSE);

        // --- HISTOGRAM (Age Distribution) ---
        String histogramFile = "age_histogram.png";
        ChartGenerator.generateAgeHistogram(patientAges, histogramFile); // NEW: Generate the chart

        // Display Chart at (0, 350)
        ResultSummaryDisplay.displayChartWindow("Chart: Age Distribution (Histogram)", histogramFile, 0, 350, JFrame.DISPOSE_ON_CLOSE);
    }

    // --- Q3 & Bar Chart: Most common conditions ---
    private static void generateConditionsSummary() throws Exception {
        int totalCases = 0;
        String topCondition = "N/A";
        Map<String, Integer> conditionCounts = new HashMap<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SqlQueryRepository.Q3_TOP_CONDITIONS)) {

            StringBuilder top10List = new StringBuilder("\nTop 10 Conditions:\n");
            int rank = 1;
            while (rs.next()) {
                String name = rs.getString("condition_name");
                int count = rs.getInt("count");

                // Data for Bar Chart
                conditionCounts.put(name, count);

                totalCases += count;
                top10List.append(String.format("%d. %s (%d cases)\n", rank++, name, count));
                if (rank == 2) topCondition = name;
            }

            String summary = String.format(
                    "SUMMARY (Q3) - Most Common Conditions:\nTotal Cases Counted (Top 10): %d\nMost Common Condition: %s%s",
                    totalCases, topCondition, top10List.toString());

            // Display Summary Text
            ResultSummaryDisplay.displaySummaryWindow("Summary: Most Common Conditions (Q3)", summary, 370, 0, JFrame.DISPOSE_ON_CLOSE);

            // --- BAR CHART (Top Conditions) ---
            String barChartFile = "conditions_bar_chart.png";
            ChartGenerator.generateConditionsBarChart(conditionCounts, barChartFile); // NEW: Generate the chart

            // Display Chart at (370, 350)
            ResultSummaryDisplay.displayChartWindow("Chart: Top Conditions (Bar Chart)", barChartFile, 370, 350, JFrame.DISPOSE_ON_CLOSE);
        }
    }

    // --- Q4 & Pie Chart: Severity distribution ---
    private static void generateSeveritySummary() throws Exception {
        int totalDiagnoses = 0;
        String highestSeverity = "N/A";
        double highestPercentage = 0;
        Map<String, Integer> severityCounts = new HashMap<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SqlQueryRepository.Q4_SEVERITY_DISTRIBUTION)) {

            while (rs.next()) {
                String severity = rs.getString("severity");
                int count = rs.getInt("count");

                // Data for Pie Chart
                severityCounts.put(severity, count);
                totalDiagnoses += count;
            }
        }

        StringBuilder severityList = new StringBuilder("\nSeverity Distribution:\n");
        for (Map.Entry<String, Integer> entry : severityCounts.entrySet()) {
            String severity = entry.getKey();
            int count = entry.getValue();
            double percentage = totalDiagnoses > 0 ? (double) count / totalDiagnoses * 100 : 0.0;
            severityList.append(String.format("- %s: %d (%.1f%%)\n", severity, count, percentage));
            if (percentage > highestPercentage) {
                highestPercentage = percentage;
                highestSeverity = severity;
            }
        }

        String summary = String.format(
                "SUMMARY (Q4) - Severity Distribution:\nTotal Diagnoses Counted: %d\nMost Frequent Severity: %s (%.1f%%)%s",
                totalDiagnoses, highestSeverity, highestPercentage, severityList.toString());

        // Display Summary Text
        ResultSummaryDisplay.displaySummaryWindow("Summary: Severity Distribution (Q4)", summary, 740, 0, JFrame.DISPOSE_ON_CLOSE);

        // --- PIE CHART (Severity Distribution) ---
        String pieChartFile = "severity_pie_chart.png";
        ChartGenerator.generateSeverityPieChart(severityCounts, pieChartFile); // NEW: Generate the chart

        // Display Chart at (740, 350)
        ResultSummaryDisplay.displayChartWindow("Chart: Severity Distribution (Pie Chart)", pieChartFile, 740, 350, JFrame.DISPOSE_ON_CLOSE);
    }

    // --- Q5: Total Treatment Counts (Shifted to Y=700) ---
    private static void generateTotalTreatmentsSummary() throws Exception {
        int totalTreatments = 0;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SqlQueryRepository.Q5_TOTAL_TREATMENT_COUNT)) {

            if (rs.next()) {
                totalTreatments = rs.getInt("total_count");
            }
        }

        String summary = String.format(
                "SUMMARY (Q5) - Total Treatment Activity:\nTotal Treatment Records: %d",
                totalTreatments);

        ResultSummaryDisplay.displaySummaryWindow("Summary: Total Treatment Counts (Q5)", summary, 0, 700, JFrame.DISPOSE_ON_CLOSE);
    }

    // --- Q6: Most-prescribed medications (Shifted to Y=700) ---
    private static void generateMedicationsSummary() throws Exception {
        int totalTreatments = 0;
        String topMedication = "N/A";
        int maxCount = 0;

        StringBuilder top10List;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SqlQueryRepository.Q6_TOP_MEDICATIONS)) {

            top10List = new StringBuilder("\nTop 10 Medications:\n");
            int rank = 1;
            while (rs.next()) {
                String name = rs.getString("medication");
                int count = rs.getInt("count");

                totalTreatments += count;
                top10List.append(String.format("%d. %s (%d prescriptions)\n", rank++, name, count));
                if (count > maxCount) maxCount = count;
                if (rank == 2) topMedication = name;
            }
        }

        String summary = String.format(
                "SUMMARY (Q6) - Most Prescribed Medications:\nTotal Treatments Counted (Top 10): %d\nMost Prescribed: %s (Count: %d)%s",
                totalTreatments, topMedication, maxCount, top10List.toString());

        ResultSummaryDisplay.displaySummaryWindow("Summary: Top Medications (Q6)", summary, 370, 700, JFrame.DISPOSE_ON_CLOSE);
    }

    // Helper method for Q2 calculation
    private static String getAgeGroup(int age) {
        if (age <= 18) return "0-18 (Child)";
        if (age <= 35) return "19-35 (Young Adult)";
        if (age <= 60) return "36-60 (Adult)";
        return "61+ (Senior)";
    }
}