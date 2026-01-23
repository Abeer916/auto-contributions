// Learning Objective: This tutorial will teach you how to parse CSV data
// in Java and represent it visually using simple ASCII bar charts.
// We will focus on reading data line by line and then mapping numerical
// values to lengths of ASCII characters to create bars.

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// We'll create a class to encapsulate our CSV parsing and chart generation logic.
public class AsciiBarChartGenerator {

    // This method reads data from a CSV file.
    // A CSV file (Comma Separated Values) stores tabular data in plain text.
    // Each line represents a row, and values within a line are separated by commas.
    public List<String[]> parseCsv(String filePath) throws IOException {
        List<String[]> data = new ArrayList<>(); // A list to store our rows. Each row will be a String array.

        // We use try-with-resources to ensure the file is closed automatically.
        // BufferedReader allows us to read text from a character-input stream efficiently.
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            // We read the file line by line until there are no more lines.
            while ((line = br.readLine()) != null) {
                // Split each line by the comma delimiter to get individual values (columns).
                String[] values = line.split(",");
                data.add(values); // Add the parsed row to our list.
            }
        }
        return data; // Return the complete dataset.
    }

    // This method generates an ASCII bar chart from the parsed data.
    // It expects data where the first column is a label and the second is a numerical value.
    // We'll assume the input data is already validated or processed to have a numerical second column.
    public void generateBarChart(List<String[]> csvData, int valueColumnIndex, char barChar) {
        System.out.println("--- ASCII Bar Chart ---");

        // Iterate through each row of the parsed CSV data.
        for (String[] row : csvData) {
            // Ensure the row has enough columns and the value column is not empty.
            if (row.length > valueColumnIndex && !row[valueColumnIndex].trim().isEmpty()) {
                String label = row[0]; // The first element is our label.
                try {
                    // Convert the value from the specified column to a double for numerical processing.
                    // We use double to handle potential decimal values, though for simple charts, int might suffice.
                    double value = Double.parseDouble(row[valueColumnIndex].trim());

                    // For simplicity, let's scale the bar length. Too large values could create very long lines.
                    // We'll map the value to a maximum bar length (e.g., 50 characters).
                    // This is a basic scaling; in real-world scenarios, you'd handle min/max values dynamically.
                    int maxBarLength = 50;
                    int barLength = (int) (value / 10.0 * maxBarLength); // Simple scaling: 10 units of value map to maxBarLength.

                    // Ensure bar length is not negative if values can be negative (though this example assumes positive).
                    if (barLength < 0) barLength = 0;

                    // Build the bar string. String.repeat() is a modern Java feature for repeating a character.
                    String bar = barChar.toString().repeat(barLength);

                    // Print the label followed by the bar.
                    // %-20s formats the string label to be left-aligned within 20 characters.
                    System.out.printf("%-20s | %s%n", label, bar);

                } catch (NumberFormatException e) {
                    // If the value column contains non-numeric data, we catch the error.
                    System.err.println("Warning: Could not parse value for label '" + label + "'. Skipping.");
                }
            }
        }
        System.out.println("-----------------------");
    }

    // The main method is the entry point of our Java program.
    public static void main(String[] args) {
        // Example Usage:
        // 1. Create a dummy CSV file for testing. Let's call it "data.csv".
        //    Contents of data.csv:
        //    Apples,15
        //    Bananas,22
        //    Cherries,8
        //    Dates,30
        //    Elderberries,12

        String csvFilePath = "data.csv"; // Replace with the actual path to your CSV file.

        // Create an instance of our chart generator class.
        AsciiBarChartGenerator chartGenerator = new AsciiBarChartGenerator();

        try {
            // Parse the CSV data.
            List<String[]> data = chartGenerator.parseCsv(csvFilePath);

            // Generate and print the bar chart.
            // We specify that the value is in the second column (index 1) and use '#' as the bar character.
            chartGenerator.generateBarChart(data, 1, '#');

        } catch (IOException e) {
            // Handle potential file reading errors.
            System.err.println("Error reading CSV file: " + e.getMessage());
        }
    }
}