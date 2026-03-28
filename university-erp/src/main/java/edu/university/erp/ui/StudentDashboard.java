package edu.university.erp.ui;

import edu.university.erp.database.CourseDB;
import edu.university.erp.model.Enrollment;
import edu.university.erp.model.Section;
import edu.university.erp.model.Student;
import edu.university.erp.service.SessionManager;
import edu.university.erp.service.StudentService;
import edu.university.erp.util.CSVExporter;
import edu.university.erp.util.PDFExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

public class StudentDashboard extends JPanel {
    
    private MainFrame parentFrame;
    private Student currentStudent;
    private JTabbedPane tabbedPane;
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_BG = new Color(236, 240, 241);
    private static final Color CARD_BG = Color.WHITE;
    
    public StudentDashboard(MainFrame parentFrame) {
        this.parentFrame = parentFrame;
        this.currentStudent = SessionManager.getInstance().getCurrentStudent();
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initComponents();
    }
    
    private void initComponents() {
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.setBackground(CARD_BG);
        styleTabPane(tabbedPane);
        
        tabbedPane.addTab("  📚 Course Catalog  ", createCourseCatalogPanel());
        tabbedPane.addTab("  📝 My Registrations  ", createMyRegistrationsPanel());
        tabbedPane.addTab("  🗓️ Timetable  ", createTimetablePanel());
        tabbedPane.addTab("  📊 My Grades  ", createMyGradesPanel());
        tabbedPane.addTab("  🎓 Transcript  ", createTranscriptPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(189, 195, 199)),
            new EmptyBorder(20, 25, 20, 25)
        ));
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(CARD_BG);
        
        JLabel nameLabel = new JLabel("👋 Welcome, " + currentStudent.getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setForeground(TEXT_COLOR);
        
        JLabel detailsLabel = new JLabel(String.format("🆔 %s  •  📖 %s  •  📅 Year %d", 
            currentStudent.getRollNo(), currentStudent.getProgram(), currentStudent.getYear()));
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsLabel.setForeground(new Color(127, 140, 141));
        detailsLabel.setBorder(new EmptyBorder(5, 0, 0, 0));
        
        infoPanel.add(nameLabel);
        infoPanel.add(detailsLabel);
        
        panel.add(infoPanel, BorderLayout.WEST);
        return panel;
    }
    
    private void styleTabPane(JTabbedPane pane) {
        pane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pane.setBackground(CARD_BG);
        pane.setForeground(TEXT_COLOR);
    }
    
    private JPanel createCourseCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(LIGHT_BG);
        
        JLabel titleLabel = new JLabel("📚 Available Sections");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        String[] columns = {"Course", "Title", "Section", "Instructor", "Schedule", "Room", "Seats", "Capacity", "Prerequisites"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = createStyledTable(model);
        loadCourseCatalog(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton registerButton = createPrimaryButton("✓ Register for Selected");
        registerButton.addActionListener(e -> handleRegister(table, model));
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadCourseCatalog(model));
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(registerButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadCourseCatalog(DefaultTableModel model) {
        model.setRowCount(0);
        List<Section> sections = StudentService.getCourseCatalog();
        
        for (Section section : sections) {
            String prerequisitesText = getPrerequisitesText(section.getCourseId());
            
            model.addRow(new Object[]{
                section.getCourseCode(),
                section.getCourseTitle(),
                section.getSectionName(),
                section.getInstructorNames(),
                section.getDayTime(),
                section.getRoom(),
                section.getAvailableSeats(),
                section.getCapacity(),
                prerequisitesText
            });
        }
    }
    
    private String getPrerequisitesText(int courseId) {
        List<Integer> prereqIds = CourseDB.getPrerequisites(courseId);
        
        if (prereqIds.isEmpty()) {
            return "None";
        }
        
        StringBuilder prereqs = new StringBuilder("⚠ Required: ");
        for (int i = 0; i < prereqIds.size(); i++) {
            var course = CourseDB.getCourseById(prereqIds.get(i));
            if (course != null) {
                prereqs.append(course.getCode());
                if (i < prereqIds.size() - 1) {
                    prereqs.append(", ");
                }
            }
        }
        
        return prereqs.toString();
    }
    
    private void handleRegister(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            MessageDialog.showWarning(this, "Please select a section to register");
            return;
        }
        
        String courseCode = (String) model.getValueAt(selectedRow, 0);
        String sectionName = (String) model.getValueAt(selectedRow, 2);
        String prerequisites = (String) model.getValueAt(selectedRow, 8);
        
        if (!prerequisites.equals("None")) {
            boolean confirm = MessageDialog.showConfirm(this, 
                "This course has prerequisites:\n" + prerequisites + "\n\n" +
                "Have you completed these courses?\n\n" +
                "Register for " + courseCode + " Section " + sectionName + "?");
            if (!confirm) return;
        } else {
            boolean confirm = MessageDialog.showConfirm(this, 
                "Register for " + courseCode + " Section " + sectionName + "?");
            if (!confirm) return;
        }
        
        List<Section> sections = StudentService.getCourseCatalog();
        Section targetSection = null;
        for (Section s : sections) {
            if (s.getCourseCode().equals(courseCode) && s.getSectionName().equals(sectionName)) {
                targetSection = s;
                break;
            }
        }
        
        if (targetSection == null) {
            MessageDialog.showError(this, "Section not found");
            return;
        }
        
        String result = StudentService.registerForSection(currentStudent.getStudentId(), targetSection.getSectionId());
        
        if (result.contains("Success") || result.contains("success")) {
            MessageDialog.showSuccess(this, result);
            loadCourseCatalog(model);
            refreshTab(1);
        } else {
            MessageDialog.showError(this, result);
        }
    }
    
    private JPanel createMyRegistrationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("📝 My Registrations");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"Course", "Title", "Section", "Instructor", "Schedule", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = createStyledTable(model);
        loadMyRegistrations(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton dropButton = createDangerButton("✕ Drop Selected");
        dropButton.addActionListener(e -> handleDrop(table, model));
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadMyRegistrations(model));
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(dropButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadMyRegistrations(DefaultTableModel model) {
        model.setRowCount(0);
        List<Enrollment> enrollments = StudentService.getMyRegistrations(currentStudent.getStudentId());
        
        for (Enrollment enrollment : enrollments) {
            model.addRow(new Object[]{
                enrollment.getCourseCode(),
                enrollment.getCourseTitle(),
                enrollment.getSectionName(),
                enrollment.getInstructorNames(),
                "TBA",
                enrollment.getStatus().getDisplayName()
            });
        }
    }
    
    private void handleDrop(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            MessageDialog.showWarning(this, "Please select a section to drop");
            return;
        }
        
        String courseCode = (String) model.getValueAt(selectedRow, 0);
        String sectionName = (String) model.getValueAt(selectedRow, 2);
        
        boolean confirm = MessageDialog.showConfirm(this, "Drop " + courseCode + " Section " + sectionName + "?");
        if (!confirm) return;
        
        List<Enrollment> enrollments = StudentService.getMyRegistrations(currentStudent.getStudentId());
        Enrollment targetEnrollment = null;
        for (Enrollment e : enrollments) {
            if (e.getCourseCode().equals(courseCode) && e.getSectionName().equals(sectionName)) {
                targetEnrollment = e;
                break;
            }
        }
        
        if (targetEnrollment == null) {
            MessageDialog.showError(this, "Enrollment not found");
            return;
        }
        
        String result = StudentService.dropSection(targetEnrollment.getEnrollmentId());
        
        if (result.contains("Success") || result.contains("success")) {
            MessageDialog.showSuccess(this, result);
            loadMyRegistrations(model);
            refreshTab(0);
        } else {
            MessageDialog.showError(this, result);
        }
    }
    
    private JPanel createTimetablePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("🗓️ My Timetable");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"Course", "Section", "Schedule", "Room", "Instructor"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = createStyledTable(model);
        loadTimetable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadTimetable(model));
        buttonPanel.add(refreshButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }
    
    private void loadTimetable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Map<String, String>> timetable = StudentService.getMyTimetable(currentStudent.getStudentId());
        
        for (Map<String, String> entry : timetable) {
            model.addRow(new Object[]{
                entry.get("courseCode") + " - " + entry.get("courseTitle"),
                entry.get("sectionName"),
                entry.get("dayTime"),
                entry.get("room"),
                entry.get("instructor")
            });
        }
    }
    
    private JPanel createMyGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("📊 My Grades");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"Course", "Title", "Section", "Quiz", "Midterm", "End-Sem", "Final", "Grade"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = createStyledTable(model);
        loadGrades(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadGrades(model));
        buttonPanel.add(refreshButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }
    
    private void loadGrades(DefaultTableModel model) {
        model.setRowCount(0);
        List<Map<String, Object>> grades = StudentService.getMyGrades(currentStudent.getStudentId());
        
        for (Map<String, Object> grade : grades) {
            model.addRow(new Object[]{
                grade.get("courseCode"),
                grade.get("courseTitle"),
                grade.get("sectionName"),
                formatScore(grade.get("quiz")),
                formatScore(grade.get("midterm")),
                formatScore(grade.get("endsem")),
                formatScore(grade.get("finalScore")),
                grade.get("letterGrade") != null ? grade.get("letterGrade") : "-"
            });
        }
    }
    
    private JPanel createTranscriptPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("🎓 Academic Transcript");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"Course", "Title", "Credits", "Semester", "Year", "Grade"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = createStyledTable(model);
        loadTranscript(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton csvButton = createSecondaryButton("📄 Download CSV");
        csvButton.addActionListener(e -> downloadTranscriptCSV());
        
        JButton pdfButton = createSuccessButton("📑 Download PDF");
        pdfButton.addActionListener(e -> downloadTranscriptPDF());
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadTranscript(model));
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(csvButton);
        buttonPanel.add(pdfButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadTranscript(DefaultTableModel model) {
        model.setRowCount(0);
        List<Map<String, String>> transcript = StudentService.generateTranscript(currentStudent.getStudentId());
        
        for (Map<String, String> entry : transcript) {
            model.addRow(new Object[]{
                entry.get("courseCode"),
                entry.get("courseTitle"),
                entry.get("credits"),
                entry.get("semester"),
                entry.get("year"),
                entry.get("grade")
            });
        }
    }
    
    private void downloadTranscriptCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Transcript as CSV");
        fileChooser.setSelectedFile(new File("transcript_" + currentStudent.getRollNo() + ".csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                List<Map<String, String>> transcript = StudentService.generateTranscript(currentStudent.getStudentId());
                CSVExporter.exportTranscriptToCSV(file.getAbsolutePath(), transcript);
                MessageDialog.showSuccess(this, "Transcript saved successfully!");
            } catch (Exception e) {
                MessageDialog.showError(this, "Failed to save transcript: " + e.getMessage());
            }
        }
    }
    
    private void downloadTranscriptPDF() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Transcript as PDF");
        fileChooser.setSelectedFile(new File("transcript_" + currentStudent.getRollNo() + ".pdf"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                List<Map<String, String>> transcript = StudentService.generateTranscript(currentStudent.getStudentId());
                PDFExporter.exportTranscriptToPDF(
                    file.getAbsolutePath(),
                    currentStudent.getFullName(),
                    currentStudent.getRollNo(),
                    currentStudent.getProgram(),
                    transcript
                );
                MessageDialog.showSuccess(this, "Transcript saved successfully!");
            } catch (Exception e) {
                MessageDialog.showError(this, "Failed to save transcript: " + e.getMessage());
            }
        }
    }
    
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 225, 227));
        table.setSelectionBackground(new Color(174, 214, 241));
        table.setSelectionForeground(TEXT_COLOR);
        table.setBackground(CARD_BG);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        return table;
    }
    
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }
    
    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(TEXT_COLOR);
        button.setBackground(new Color(236, 240, 241));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(220, 225, 227));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(236, 240, 241));
            }
        });
        
        return button;
    }
    
    private JButton createSuccessButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(SUCCESS_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(SUCCESS_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SUCCESS_COLOR);
            }
        });
        
        return button;
    }
    
    private JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(DANGER_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(DANGER_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(DANGER_COLOR);
            }
        });
        
        return button;
    }
    
    private String formatScore(Object score) {
        if (score == null) return "-";
        if (score instanceof Double) {
            return String.format("%.2f", (Double) score);
        }
        return score.toString();
    }
    
    private void refreshTab(int tabIndex) {
        int currentTab = tabbedPane.getSelectedIndex();
        tabbedPane.setSelectedIndex(tabIndex);
        tabbedPane.setSelectedIndex(currentTab);
    }
}