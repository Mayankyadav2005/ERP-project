package edu.university.erp.ui;

import edu.university.erp.model.Instructor;
import edu.university.erp.model.Section;
import edu.university.erp.service.InstructorService;
import edu.university.erp.service.SessionManager;
import edu.university.erp.util.CSVExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class InstructorDashboard extends JPanel {

    private final MainFrame parentFrame;
    private final Instructor currentInstructor;
    private JTabbedPane tabbedPane;
    private Section selectedSection;

    private JTable sectionsTable;
    private DefaultTableModel sectionsModel;
    private final List<Section> sectionRowCache = new ArrayList<>();

    private JTable gradeTable;
    private DefaultTableModel gradeModel;
    private JLabel selectedSectionLabel;
    private final List<Integer> enrollmentIdList = new ArrayList<>();

    private JTextArea statsArea;

    private JPanel mySectionsPanel;
    private JPanel gradebookPanel;
    private JPanel statisticsPanel;
    private JPanel exportPanel;
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_BG = new Color(236, 240, 241);
    private static final Color CARD_BG = Color.WHITE;

    public InstructorDashboard(MainFrame parentFrame) {
        this.parentFrame = parentFrame;
        this.currentInstructor = SessionManager.getInstance().getCurrentInstructor();
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initComponents();
    }

    private void initComponents() {
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        mySectionsPanel = createMySectionsPanel();
        gradebookPanel = createGradebookPanel();
        statisticsPanel = createStatisticsPanel();
        exportPanel = createExportPanel();

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.setBackground(CARD_BG);
        
        tabbedPane.addTab("  📚 My Sections  ", mySectionsPanel);
        tabbedPane.addTab("  📝 Gradebook  ", gradebookPanel);
        tabbedPane.addTab("  📊 Statistics  ", statisticsPanel);
        tabbedPane.addTab("  📤 Export Grades  ", exportPanel);

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 1 && selectedSection != null) {
                SwingUtilities.invokeLater(() -> loadGradebook());
            } else if (idx == 2 && selectedSection != null) {
                SwingUtilities.invokeLater(() -> loadStatistics());
            }
        });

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
        
        JLabel nameLabel = new JLabel("👨‍🏫 Welcome, " + currentInstructor.getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setForeground(TEXT_COLOR);
        
        JLabel detailsLabel = new JLabel("🏛️ " + currentInstructor.getDepartment() + " Department");
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsLabel.setForeground(new Color(127, 140, 141));
        detailsLabel.setBorder(new EmptyBorder(5, 0, 0, 0));
        
        infoPanel.add(nameLabel);
        infoPanel.add(detailsLabel);
        
        panel.add(infoPanel, BorderLayout.WEST);
        return panel;
    }

    private JPanel createMySectionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("📚 My Teaching Sections (All Semesters)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] sectionColumns = {
            "Course", "Title", "Section", "Semester", "Year", "Schedule", "Room", "Enrolled", "Capacity"
        };
        sectionsModel = new DefaultTableModel(sectionColumns, 0) {
            @Override 
            public boolean isCellEditable(int r, int c) { return false; }
        };
        
        sectionsTable = createStyledTable(sectionsModel);
        sectionsTable.setName("sectionsTable");
        
        JScrollPane scrollPane = new JScrollPane(sectionsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton selectButton = createPrimaryButton("✓ Select Section for Grading");
        selectButton.addActionListener(e -> handleSelectSection());

        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadMySections());

        buttonPanel.add(refreshButton);
        buttonPanel.add(selectButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        SwingUtilities.invokeLater(() -> loadMySections());
        
        return panel;
    }

    private void loadMySections() {
        if (sectionsModel == null || sectionsTable == null) return;
        
        sectionsModel.setRowCount(0);
        sectionRowCache.clear();
        
        List<Section> sections = InstructorService.getMySections(currentInstructor.getInstructorId());
        
        for (Section s : sections) {
            sectionRowCache.add(s);
            sectionsModel.addRow(new Object[]{
                    s.getCourseCode(),
                    s.getCourseTitle(),
                    s.getSectionName(),
                s.getSemester(),
                s.getYear(),
                    s.getDayTime(),
                    s.getRoom(),
                    s.getEnrolledCount(),
                    s.getCapacity()
            });
        }
    }

    private void handleSelectSection() {
        if (sectionsTable == null) return;
        
        int viewRow = sectionsTable.getSelectedRow();
        if (viewRow == -1) {
            showWarning("Please select a section");
            return;
        }

        int modelRow = sectionsTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= sectionRowCache.size()) {
            showError("Unable to resolve the selected section");
                return;
        }

        selectedSection = sectionRowCache.get(modelRow);
        updateSelectedSectionLabel();
        showSuccess("Selected: " + selectedSection.getCourseCode() + " Section " + selectedSection.getSectionName());
        tabbedPane.setSelectedIndex(1);
    }

    private JPanel createGradebookPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(LIGHT_BG);
        
        JLabel titleLabel = new JLabel("📝 Gradebook");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);

        selectedSectionLabel = new JLabel("No section selected");
        selectedSectionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        selectedSectionLabel.setForeground(new Color(127, 140, 141));

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(selectedSectionLabel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        String[] gradeColumns = {
            "Roll No", "Student Name", "Quiz", "Midterm", "End-Sem", "Final Score", "Grade"
        };
        
        gradeModel = new DefaultTableModel(gradeColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col >= 2 && col <= 4;
            }
            
            @Override
            public Class<?> getColumnClass(int col) {
                if (col >= 2 && col <= 5) return Double.class;
                return String.class;
            }
        };

        gradeTable = createStyledTable(gradeModel);
        gradeTable.setName("gradeTable");

        JScrollPane scrollPane = new JScrollPane(gradeTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton loadButton = createSecondaryButton("🔄 Load Section");
        loadButton.addActionListener(e -> {
            if (!ensureSectionSelected()) return;
            loadGradebook();
            showInfo("Gradebook refreshed");
        });

        JButton saveButton = createSuccessButton("💾 Save Grades");
        saveButton.addActionListener(e -> saveGradesToDB());

        JButton computeButton = createPrimaryButton("🧮 Compute All Final Grades");
        computeButton.addActionListener(e -> computeAllGrades());

        buttonPanel.add(loadButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(computeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private void loadGradebook() {
        if (gradeModel == null || gradeTable == null) {
            showError("Gradebook table not initialized properly");
            return;
        }

        gradeModel.setRowCount(0);
        enrollmentIdList.clear();
        stopActiveGradeEdit();

        if (selectedSection == null) {
            updateSelectedSectionLabel();
            showWarning("Please select a section from 'My Sections' tab first");
            return;
        }
        
        try {
            List<Map<String, Object>> students = InstructorService.getSectionStudents(selectedSection.getSectionId());
            updateSelectedSectionLabel(students.size());

            if (students.isEmpty()) {
                showInfo("No students enrolled in this section yet");
            }

        for (Map<String, Object> s : students) {
            Integer enrollmentId = (Integer) s.get("enrollmentId");
            enrollmentIdList.add(enrollmentId);

                Object finalScoreObj = s.get("finalScore");
                Object letterGradeObj = s.get("letterGrade");
                
                Double finalScoreForTable = parseScoreForEdit(finalScoreObj);
                String letterGradeForTable = (letterGradeObj != null) ? letterGradeObj.toString() : "";

            gradeModel.addRow(new Object[]{
                    s.get("rollNo"),
                    s.get("name"),
                    parseScoreForEdit(s.get("quiz")),
                    parseScoreForEdit(s.get("midterm")),
                    parseScoreForEdit(s.get("endsem")),
                    finalScoreForTable,
                    letterGradeForTable
                });
            }

            gradeModel.fireTableDataChanged();
            gradeTable.repaint();
            
        } catch (Exception e) {
            showError("Error loading gradebook: " + e.getMessage());
        }
    }

    private void updateSelectedSectionLabel() {
        updateSelectedSectionLabel(-1);
    }

    private void updateSelectedSectionLabel(int studentCount) {
        if (selectedSectionLabel == null) return;
        if (selectedSection == null) {
            selectedSectionLabel.setText("No section selected");
            return;
        }

        StringBuilder sb = new StringBuilder()
            .append(selectedSection.getCourseCode())
            .append(" Sec ").append(selectedSection.getSectionName())
            .append(" | ").append(selectedSection.getSemester())
            .append(" ").append(selectedSection.getYear());

        if (studentCount >= 0) {
            sb.append(" | Students: ").append(studentCount);
        }

        selectedSectionLabel.setText(sb.toString());
    }

    private boolean ensureSectionSelected() {
        if (selectedSection == null) {
            showWarning("Please select a section from 'My Sections' first.");
            return false;
        }
        return true;
    }

    private void stopActiveGradeEdit() {
        if (gradeTable != null && gradeTable.isEditing()) {
            gradeTable.getCellEditor().stopCellEditing();
        }
    }

    private void saveGradesToDB() {
        if (!ensureSectionSelected()) return;

        GradePersistResult persistResult = persistGradesFromTable();
        if (persistResult.hasErrors()) {
            showError(formatPersistenceErrors(persistResult.getErrors()));
            return;
        }

        if (persistResult.getRowsTouched() == 0) {
            showInfo("No grade changes to save.");
            return;
        }

        showSuccess("Saved grades for " + persistResult.getRowsTouched() + " students.");
        loadGradebook();
    }

    private GradePersistResult persistGradesFromTable() {
        GradePersistResult result = new GradePersistResult();
        if (gradeModel == null || enrollmentIdList.isEmpty()) return result;

        stopActiveGradeEdit();

        int rows = gradeModel.getRowCount();
        
        for (int row = 0; row < rows && row < enrollmentIdList.size(); row++) {
            int enrollmentId = enrollmentIdList.get(row);
            boolean updated = false;

            updated |= saveGradeComponent(row, 2, "QUIZ", enrollmentId, result);
            updated |= saveGradeComponent(row, 3, "MIDTERM", enrollmentId, result);
            updated |= saveGradeComponent(row, 4, "ENDSEM", enrollmentId, result);

            if (updated) {
                result.incrementRowsTouched();
            }
        }

        return result;
    }

    private boolean saveGradeComponent(int row, int column, String component, int enrollmentId, GradePersistResult result) {
        Double score = getScoreFromCell(row, column);
        if (score == null) return false;

        String error = InstructorService.enterGrade(
                        currentInstructor.getInstructorId(),
                        enrollmentId,
            component,
            score
        );

        if (error != null) {
            result.addError("Row " + (row + 1) + " - " + component + ": " + error);
            return false;
        }

        return true;
    }

    private Double getScoreFromCell(int row, int column) {
        Object value = gradeModel.getValueAt(row, column);
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Integer) return ((Integer) value).doubleValue();
        try {
            String str = value.toString().trim();
            if (str.isEmpty()) return null;
            return Double.valueOf(str);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void computeAllGrades() {
        if (!ensureSectionSelected()) return;

        if (!showConfirm("Compute final grades for all students in section " +
                        selectedSection.getCourseCode() + " " +
                        selectedSection.getSectionName() + "?\n\n" +
                        "This will save any unsaved grade changes first.")) {
            return;
        }

        GradePersistResult persistResult = persistGradesFromTable();
        if (persistResult.hasErrors()) {
            showError(formatPersistenceErrors(persistResult.getErrors()));
            return;
        }

        String result = InstructorService.computeAllFinalGrades(
                currentInstructor.getInstructorId(),
                selectedSection.getSectionId()
        );

        showSuccess(result);
        
        SwingUtilities.invokeLater(() -> {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        loadGradebook();
        });
    }

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("📊 Class Statistics");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        statsArea = new JTextArea(10, 40);
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        statsArea.setBackground(CARD_BG);
        statsArea.setForeground(TEXT_COLOR);
        statsArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JScrollPane scrollPane = new JScrollPane(statsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh Statistics");
        refreshButton.addActionListener(e -> loadStatistics());
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadStatistics() {
        if (selectedSection == null) {
            statsArea.setText("Please select a section from 'My Sections' first.");
            return;
        }

        Map<String, Object> stats = InstructorService.getSectionStatistics(
                currentInstructor.getInstructorId(),
                selectedSection.getSectionId()
        );

        if (stats.containsKey("error")) {
            statsArea.setText("Error: " + stats.get("error"));
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════\n");
        sb.append("  SECTION STATISTICS\n");
        sb.append("═══════════════════════════════════════════════════════\n\n");
        sb.append("Section: ").append(selectedSection.getCourseCode())
          .append(" - ").append(selectedSection.getSectionName()).append("\n\n");
        sb.append("Total Students: ").append(stats.get("totalStudents")).append("\n\n");
        sb.append("───────────────────────────────────────────────────────\n");
        sb.append("  AVERAGE SCORES\n");
        sb.append("───────────────────────────────────────────────────────\n\n");
        sb.append("  Quiz:          ").append(stats.get("quizAverage")).append("\n");
        sb.append("  Midterm:       ").append(stats.get("midtermAverage")).append("\n");
        sb.append("  End-Sem:       ").append(stats.get("endsemAverage")).append("\n");
        sb.append("  Final:         ").append(stats.get("finalAverage")).append("\n");
        sb.append("\n═══════════════════════════════════════════════════════\n");

        statsArea.setText(sb.toString());
    }

    private JPanel createExportPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("📤 Export Grades");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(30, 30, 30, 30)
        ));

        JLabel iconLabel = new JLabel("📊", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instructionTitle = new JLabel("Export Grades to CSV Format");
        instructionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        instructionTitle.setForeground(TEXT_COLOR);
        instructionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        instructionTitle.setBorder(new EmptyBorder(20, 0, 15, 0));

        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setWrapStyleWord(true);
        infoArea.setLineWrap(true);
        infoArea.setBackground(CARD_BG);
        infoArea.setForeground(new Color(127, 140, 141));
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoArea.setText(
            "Follow these steps to export grades:\n\n" +
            "1. Select a section from 'My Sections' tab\n" +
            "2. Navigate to this 'Export Grades' tab\n" +
            "3. Click 'Export to CSV' button below\n" +
            "4. Choose a file location and save\n\n" +
            "The CSV file will contain all student grades for the selected section."
        );
        infoArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoArea.setBorder(new EmptyBorder(0, 20, 20, 20));

        contentPanel.add(iconLabel);
        contentPanel.add(instructionTitle);
        contentPanel.add(infoArea);

        panel.add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton exportButton = createSuccessButton("📥 Export to CSV");
        exportButton.setPreferredSize(new Dimension(180, 45));
        exportButton.addActionListener(e -> handleExportCSV());
        buttonPanel.add(exportButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void handleExportCSV() {
        if (selectedSection == null) {
            showWarning("Please select a section from 'My Sections' tab first");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Grades as CSV");
        chooser.setSelectedFile(new File(
            "grades_" + selectedSection.getCourseCode() + "_" + selectedSection.getSectionName() + ".csv"
        ));

        Component dialogParent = parentFrame != null ? parentFrame : this;
        int result = chooser.showSaveDialog(dialogParent);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                List<Map<String, String>> exportData = InstructorService.prepareGradesForExport(
                                currentInstructor.getInstructorId(),
                                selectedSection.getSectionId()
                        );
                CSVExporter.exportGradesToCSV(
                        chooser.getSelectedFile().getAbsolutePath(),
                        exportData
                );
                showSuccess("Grades exported successfully!");
            } catch (Exception ex) {
                showError("Failed to export grades: " + ex.getMessage());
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
        
        return table;
    }

    private Double parseScoreForEdit(Object value) {
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Integer) return ((Integer) value).doubleValue();
        try {
            String str = value.toString().trim();
            if (str.isEmpty()) return null;
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatPersistenceErrors(List<String> errors) {
        return "Some grades could not be saved:\n" + String.join("\n", errors);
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

    private void showError(String message) {
        try {
            MessageDialog.showError(this, message);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showWarning(String message) {
        try {
            MessageDialog.showWarning(this, message);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showSuccess(String message) {
        try {
            MessageDialog.showSuccess(this, message);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showInfo(String message) {
        try {
            MessageDialog.showInfo(this, message);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private boolean showConfirm(String message) {
        try {
            return MessageDialog.showConfirm(this, message);
        } catch (Exception e) {
            int result = JOptionPane.showConfirmDialog(this, message, "Confirm", 
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            return result == JOptionPane.YES_OPTION;
        }
    }

    private static class GradePersistResult {
        private int rowsTouched;
        private final List<String> errors = new ArrayList<>();

        void incrementRowsTouched() {
            rowsTouched++;
        }

        int getRowsTouched() {
            return rowsTouched;
        }

        void addError(String error) {
            errors.add(error);
        }

        List<String> getErrors() {
            return errors;
        }

        boolean hasErrors() {
            return !errors.isEmpty();
        }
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
}