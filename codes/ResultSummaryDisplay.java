package org.example;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ImageIcon; // NEW
import javax.swing.JLabel;    // NEW
import javax.swing.JOptionPane; // NEW
import java.awt.BorderLayout;
import java.awt.Dimension;

public class ResultSummaryDisplay {

    // Existing method to display text summary
    public static void displaySummaryWindow(String title, String summaryText, int x, int y, int closeOperation) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(closeOperation);
        frame.setLayout(new BorderLayout());

        JTextArea textArea = new JTextArea(summaryText);
        textArea.setEditable(false);
        textArea.setFont(new JTextArea().getFont());

        JScrollPane scrollPane = new JScrollPane(textArea);

        frame.setPreferredSize(new Dimension(350, 300));

        frame.add(scrollPane, BorderLayout.CENTER);

        frame.pack();
        frame.setLocation(x, y);
        frame.setVisible(true);
    }

    // NEW method to display image chart
    public static void displayChartWindow(String title, String imagePath, int x, int y, int closeOperation) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(closeOperation);
        frame.setLayout(new BorderLayout());

        try {
            // Load the image from the specified path
            ImageIcon imageIcon = new ImageIcon(imagePath);
            JLabel imageLabel = new JLabel(imageIcon);

            frame.add(imageLabel, BorderLayout.CENTER);
            frame.pack(); // Adjust size to fit the image
            frame.setLocation(x, y);
            frame.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to load chart image: " + imagePath + "\nError: " + e.getMessage(), "Chart Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}