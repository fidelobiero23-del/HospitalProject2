package org.example;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.statistics.HistogramDataset;
import org.jfree.data.statistics.HistogramType;
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ChartGenerator {

    // Helper method to save the chart as a PNG file
    private static void saveChart(JFreeChart chart, String fileName) throws IOException {
        int width = 450;
        int height = 300;
        // Make the background white for clean display
        chart.getPlot().setBackgroundPaint(Color.WHITE);
        // Save the chart as a PNG file
        ChartUtils.saveChartAsPNG(new File(fileName), chart, width, height);
        System.out.println("  ✅   Chart saved as: " + fileName);
    }

    // 1. Bar Chart (Top Conditions)
    public static void generateConditionsBarChart(Map<String, Integer> conditions, String fileName) throws IOException {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // Add top 10 conditions to the dataset
        conditions.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> dataset.addValue(entry.getValue(), "Cases", entry.getKey()));

        JFreeChart chart = ChartFactory.createBarChart(
                "Top Conditions",  // Chart title
                "Condition",       // X-axis label
                "Count",           // Y-axis label
                dataset,           // Data
                PlotOrientation.VERTICAL,
                false, true, false);

        saveChart(chart, fileName);
    }

    // 2. Pie Chart (Severity Distribution)
    public static void generateSeverityPieChart(Map<String, Integer> severity, String fileName) throws IOException {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        severity.forEach(dataset::setValue);

        JFreeChart chart = ChartFactory.createPieChart(
                "Severity Distribution", // Chart title
                dataset,                 // Data
                true,                    // Include legend
                true, false);

        saveChart(chart, fileName);
    }

    // 3. Histogram (Age Distribution)
    public static void generateAgeHistogram(List<Integer> ages, String fileName) throws IOException {
        // Convert List<Integer> to double[]
        double[] ageArray = ages.stream().mapToDouble(Integer::doubleValue).toArray();

        HistogramDataset dataset = new HistogramDataset();
        dataset.setType(HistogramType.FREQUENCY);
        // Set 10 bins for ages 0 to 100
        dataset.addSeries("Ages", ageArray, 10, 0.0, 100.0);

        JFreeChart chart = ChartFactory.createHistogram(
                "Patient Age Distribution", // Chart title
                "Age Group",                // X-axis label
                "Number of Patients",       // Y-axis label
                dataset,                    // Data
                PlotOrientation.VERTICAL,
                false, true, false);

        saveChart(chart, fileName);
    }
}
