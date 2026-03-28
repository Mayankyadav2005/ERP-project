package edu.university.erp.util;

import com.opencsv.CSVWriter;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Utility class for exporting data to CSV format
 * BONUS FEATURE: CSV Export (+3 points)
 */
public class CSVExporter {
    
    /**
     * Export grades to CSV file
     * @param filePath Path to save the CSV file
     * @param gradeData List of maps containing student grade information
     * @throws IOException if file writing fails
     */
    public static void exportGradesToCSV(String filePath, List<Map<String, String>> gradeData) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            // Write header
            String[] header = {"Roll No", "Student Name", "Quiz", "Midterm", "End-Sem", "Final Score", "Letter Grade"};
            writer.writeNext(header);
            
            // Write data rows
            for (Map<String, String> row : gradeData) {
                String[] data = {
                    row.getOrDefault("rollNo", ""),
                    row.getOrDefault("studentName", ""),
                    row.getOrDefault("quiz", ""),
                    row.getOrDefault("midterm", ""),
                    row.getOrDefault("endsem", ""),
                    row.getOrDefault("finalScore", ""),
                    row.getOrDefault("letterGrade", "")
                };
                writer.writeNext(data);
            }
        }
    }
    
    /**
     * Export transcript to CSV file
     * @param filePath Path to save the CSV file
     * @param transcriptData List of maps containing transcript information
     * @throws IOException if file writing fails
     */
    public static void exportTranscriptToCSV(String filePath, List<Map<String, String>> transcriptData) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            // Write header
            String[] header = {"Course Code", "Course Title", "Credits", "Semester", "Year", "Grade"};
            writer.writeNext(header);
            
            // Write data rows
            for (Map<String, String> row : transcriptData) {
                String[] data = {
                    row.getOrDefault("courseCode", ""),
                    row.getOrDefault("courseTitle", ""),
                    row.getOrDefault("credits", ""),
                    row.getOrDefault("semester", ""),
                    row.getOrDefault("year", ""),
                    row.getOrDefault("grade", "")
                };
                writer.writeNext(data);
            }
        }
    }
    
    private CSVExporter() {
        // Prevent instantiation
    }
}
