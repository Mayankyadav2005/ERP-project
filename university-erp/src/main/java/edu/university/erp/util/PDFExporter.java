package edu.university.erp.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Utility class for exporting data to PDF format
 */
public class PDFExporter {
    
    /**
     * Export transcript to PDF file
     * @param filePath Path to save the PDF file
     * @param studentName Name of the student
     * @param rollNo Roll number of the student
     * @param program Program/degree name
     * @param transcriptData List of maps containing transcript information
     * @throws DocumentException if PDF creation fails
     * @throws IOException if file writing fails
     */
    public static void exportTranscriptToPDF(String filePath, String studentName, String rollNo, 
                                             String program, List<Map<String, String>> transcriptData) 
            throws DocumentException, IOException {
        
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();
        
        // Add title
        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Academic Transcript", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        document.add(new Paragraph(" ")); // Empty line
        
        // Add student info
        Font normalFont = new Font(Font.HELVETICA, 12, Font.NORMAL);
        document.add(new Paragraph("Student Name: " + studentName, normalFont));
        document.add(new Paragraph("Roll Number: " + rollNo, normalFont));
        document.add(new Paragraph("Program: " + program, normalFont));
        
        document.add(new Paragraph(" ")); // Empty line
        
        // Create table
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        
        // Add table headers
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);
        addTableHeader(table, "Course Code", headerFont);
        addTableHeader(table, "Course Title", headerFont);
        addTableHeader(table, "Credits", headerFont);
        addTableHeader(table, "Semester", headerFont);
        addTableHeader(table, "Year", headerFont);
        addTableHeader(table, "Grade", headerFont);
        
        // Add data rows
        Font cellFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
        for (Map<String, String> row : transcriptData) {
            addTableCell(table, row.getOrDefault("courseCode", ""), cellFont);
            addTableCell(table, row.getOrDefault("courseTitle", ""), cellFont);
            addTableCell(table, row.getOrDefault("credits", ""), cellFont);
            addTableCell(table, row.getOrDefault("semester", ""), cellFont);
            addTableCell(table, row.getOrDefault("year", ""), cellFont);
            addTableCell(table, row.getOrDefault("grade", ""), cellFont);
        }
        
        document.add(table);
        
        document.add(new Paragraph(" ")); // Empty line
        
        // Add generation date
        Font footerFont = new Font(Font.HELVETICA, 9, Font.ITALIC);
        Paragraph footer = new Paragraph("Generated on: " + java.time.LocalDate.now(), footerFont);
        footer.setAlignment(Element.ALIGN_RIGHT);
        document.add(footer);
        
        document.close();
    }
    
    private static void addTableHeader(PdfPTable table, String headerText, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(headerText, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(new java.awt.Color(200, 200, 200));
        cell.setPadding(5);
        table.addCell(cell);
    }
    
    private static void addTableCell(PdfPTable table, String cellText, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(cellText, font));
        cell.setPadding(5);
        table.addCell(cell);
    }
    
    private PDFExporter() {
        // Prevent instantiation
    }
}
