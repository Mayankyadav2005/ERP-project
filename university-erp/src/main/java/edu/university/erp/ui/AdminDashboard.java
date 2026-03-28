package edu.university.erp.ui;

import edu.university.erp.model.Course;
import edu.university.erp.model.Instructor;
import edu.university.erp.model.Section;
import edu.university.erp.model.Student;
import edu.university.erp.service.AdminService;
import edu.university.erp.service.ValidationService;
import edu.university.erp.database.CourseDB;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JPanel {
    
    private MainFrame parentFrame;
    private JTabbedPane tabbedPane;
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color INFO_COLOR = new Color(52, 152, 219);
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    private static final Color LIGHT_BG = new Color(236, 240, 241);
    private static final Color CARD_BG = Color.WHITE;
    
    public AdminDashboard(MainFrame parentFrame) {
        this.parentFrame = parentFrame;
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
        
        tabbedPane.addTab("  👥 Manage Users  ", createManageUsersPanel());
        tabbedPane.addTab("  📚 Manage Courses  ", createManageCoursesPanel());
        tabbedPane.addTab("  🏫 Manage Sections  ", createManageSectionsPanel());
        tabbedPane.addTab("  ⚙️ System Settings  ", createSystemSettingsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(189, 195, 199)),
            new EmptyBorder(20, 25, 20, 25)
        ));
        
        JLabel titleLabel = new JLabel("🛡️ Administrator Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_COLOR);
        
        panel.add(titleLabel, BorderLayout.WEST);
        return panel;
    }
    
    private JPanel createManageUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("👥 Manage Users");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setBorder(null);
        
        JPanel studentsPanel = createStudentsPanel();
        JPanel instructorsPanel = createInstructorsPanel();
        
        splitPane.setTopComponent(studentsPanel);
        splitPane.setBottomComponent(instructorsPanel);
        
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel("🎓 Students");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] studentColumns = {"Roll No", "Name", "Program", "Year", "Email"};
        DefaultTableModel studentModel = new DefaultTableModel(studentColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable studentTable = createStyledTable(studentModel);
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JButton addStudentButton = createSuccessButton("➕ Add Student");
        addStudentButton.addActionListener(e -> showAddStudentDialog(studentModel));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.add(addStudentButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        loadStudents(studentModel);
        return panel;
    }
    
    private JPanel createInstructorsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel("👨‍🏫 Instructors");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] instructorColumns = {"Name", "Department", "Email"};
        DefaultTableModel instructorModel = new DefaultTableModel(instructorColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable instructorTable = createStyledTable(instructorModel);
        
        JScrollPane scrollPane = new JScrollPane(instructorTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JButton addInstructorButton = createSuccessButton("➕ Add Instructor");
        addInstructorButton.addActionListener(e -> showAddInstructorDialog(instructorModel));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.add(addInstructorButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        loadInstructors(instructorModel);
        return panel;
    }
    
    private void loadStudents(DefaultTableModel model) {
        model.setRowCount(0);
        List<Student> students = AdminService.getAllStudents();
        
        for (Student student : students) {
            model.addRow(new Object[]{
                student.getRollNo(),
                student.getFullName(),
                student.getProgram(),
                student.getYear(),
                student.getEmail()
            });
        }
    }
    
    private void loadInstructors(DefaultTableModel model) {
        model.setRowCount(0);
        List<Instructor> instructors = AdminService.getAllInstructors();
        
        for (Instructor instructor : instructors) {
            model.addRow(new Object[]{
                instructor.getFullName(),
                instructor.getDepartment(),
                instructor.getEmail()
            });
        }
    }
    
    private void showAddStudentDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Student", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JLabel titleLabel = new JLabel("🎓 Add New Student");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_BG);
        
        JTextField usernameField = createFormTextField();
        JPasswordField passwordField = createFormPasswordField();
        JTextField rollNoField = createFormTextField();
        JTextField firstNameField = createFormTextField();
        JTextField lastNameField = createFormTextField();
        JTextField emailField = createFormTextField();
        JTextField programField = createFormTextField();
        JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        styleSpinner(yearSpinner);
        
        addFormField(formPanel, "Username", usernameField);
        addFormField(formPanel, "Password", passwordField);
        addFormField(formPanel, "Roll Number", rollNoField);
        addFormField(formPanel, "First Name", firstNameField);
        addFormField(formPanel, "Last Name", lastNameField);
        addFormField(formPanel, "Email", emailField);
        addFormField(formPanel, "Program", programField);
        addFormField(formPanel, "Year", yearSpinner);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        JButton cancelButton = createSecondaryButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        
        JButton saveButton = createPrimaryButton("💾 Save Student");
        saveButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String rollNo = rollNoField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String program = programField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty() || rollNo.isEmpty() || 
                firstName.isEmpty() || lastName.isEmpty() || program.isEmpty()) {
                MessageDialog.showError(this, "All fields except email are required!");
                return;
            }
            
            if (password.length() < 6) {
                MessageDialog.showError(this, "Password must be at least 6 characters!");
                return;
            }
            
            if (!email.isEmpty() && !email.contains("@")) {
                MessageDialog.showError(this, "Invalid email format!");
                return;
            }
            
            String message = AdminService.createStudent(
                username, password, rollNo, firstName, lastName, 
                email, program, (Integer) yearSpinner.getValue()
            );
            
            if (message.contains("success")) {
                MessageDialog.showSuccess(this, message);
                loadStudents(model);
                dialog.dispose();
            } else {
                MessageDialog.showError(this, message);
            }
        });
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showAddInstructorDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Instructor", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JLabel titleLabel = new JLabel("👨‍🏫 Add New Instructor");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_BG);
        
        JTextField usernameField = createFormTextField();
        JPasswordField passwordField = createFormPasswordField();
        JTextField firstNameField = createFormTextField();
        JTextField lastNameField = createFormTextField();
        JTextField emailField = createFormTextField();
        JTextField departmentField = createFormTextField();
        
        addFormField(formPanel, "Username", usernameField);
        addFormField(formPanel, "Password", passwordField);
        addFormField(formPanel, "First Name", firstNameField);
        addFormField(formPanel, "Last Name", lastNameField);
        addFormField(formPanel, "Email", emailField);
        addFormField(formPanel, "Department", departmentField);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        JButton cancelButton = createSecondaryButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        
        JButton saveButton = createPrimaryButton("💾 Save Instructor");
        saveButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty() || firstName.isEmpty() || 
                lastName.isEmpty() || department.isEmpty()) {
                MessageDialog.showError(this, "All fields except email are required!");
                return;
            }
            
            if (password.length() < 6) {
                MessageDialog.showError(this, "Password must be at least 6 characters!");
                return;
            }
            
            if (!email.isEmpty() && !email.contains("@")) {
                MessageDialog.showError(this, "Invalid email format!");
                return;
            }
            
            String message = AdminService.createInstructor(
                username, password, firstName, lastName, email, department
            );
            
            if (message.contains("success")) {
                MessageDialog.showSuccess(this, message);
                loadInstructors(model);
                dialog.dispose();
            } else {
                MessageDialog.showError(this, message);
            }
        });
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private JPanel createManageCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("📚 Manage Courses");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"Code", "Title", "Credits", "Quiz %", "Midterm %", "End-Sem %"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = createStyledTable(model);
        
        loadCourses(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton addCourseButton = createSuccessButton("➕ Add Course");
        addCourseButton.addActionListener(e -> showAddCourseDialog(model));
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadCourses(model));
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(addCourseButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadCourses(DefaultTableModel model) {
        model.setRowCount(0);
        List<Course> courses = AdminService.getAllCourses();
        
        for (Course course : courses) {
            model.addRow(new Object[]{
                course.getCode(),
                course.getTitle(),
                course.getCredits(),
                course.getWeightQuiz(),
                course.getWeightMidterm(),
                course.getWeightEndsem()
            });
        }
    }
    
    private void showAddCourseDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Course", true);
        dialog.setSize(550, 650);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JLabel titleLabel = new JLabel("📚 Add New Course");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_BG);
        
        JTextField codeField = createFormTextField();
        JTextField titleField = createFormTextField();
        JSpinner creditsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
        styleSpinner(creditsSpinner);
        
        JTextArea descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        JSpinner quizSpinner = new JSpinner(new SpinnerNumberModel(20, 0, 100, 5));
        styleSpinner(quizSpinner);
        JSpinner midtermSpinner = new JSpinner(new SpinnerNumberModel(30, 0, 100, 5));
        styleSpinner(midtermSpinner);
        JSpinner endsemSpinner = new JSpinner(new SpinnerNumberModel(50, 0, 100, 5));
        styleSpinner(endsemSpinner);
        
        List<Course> existingCourses = AdminService.getAllCourses();
        JList<String> prerequisiteList = new JList<>();
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (Course c : existingCourses) {
            listModel.addElement(c.getCode() + " - " + c.getTitle());
        }
        prerequisiteList.setModel(listModel);
        prerequisiteList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        prerequisiteList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane prereqScrollPane = new JScrollPane(prerequisiteList);
        prereqScrollPane.setPreferredSize(new Dimension(200, 80));
        prereqScrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        addFormField(formPanel, "Course Code", codeField);
        addFormField(formPanel, "Title", titleField);
        addFormField(formPanel, "Credits", creditsSpinner);
        addFormField(formPanel, "Description", new JScrollPane(descriptionArea));
        addFormField(formPanel, "Prerequisites (Optional)", prereqScrollPane);
        addFormField(formPanel, "Quiz Weight (%)", quizSpinner);
        addFormField(formPanel, "Midterm Weight (%)", midtermSpinner);
        addFormField(formPanel, "End-Sem Weight (%)", endsemSpinner);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        JButton cancelButton = createSecondaryButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        
        JButton saveButton = createPrimaryButton("💾 Save Course");
        saveButton.addActionListener(e -> {
            String code = codeField.getText().trim();
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            
            if (code.isEmpty() || title.isEmpty()) {
                MessageDialog.showError(this, "Course code and title are required!");
                return;
            }
            
            int quizWeight = (Integer) quizSpinner.getValue();
            int midtermWeight = (Integer) midtermSpinner.getValue();
            int endsemWeight = (Integer) endsemSpinner.getValue();
            
            if (quizWeight + midtermWeight + endsemWeight != 100) {
                MessageDialog.showError(this, "Grade weights must sum to 100%!\nCurrent sum: " + 
                    (quizWeight + midtermWeight + endsemWeight) + "%");
                return;
            }
            
            String message = AdminService.createCourse(
                code, title, (Integer) creditsSpinner.getValue(),
                description, quizWeight, midtermWeight, endsemWeight
            );
            
            if (message.contains("success")) {
                int[] selectedIndices = prerequisiteList.getSelectedIndices();
                if (selectedIndices.length > 0) {
                    List<Course> allCourses = AdminService.getAllCourses();
                    Course newCourse = null;
                    for (Course c : allCourses) {
                        if (c.getCode().equals(code)) {
                            newCourse = c;
                            break;
                        }
                    }
                    
                    if (newCourse != null) {
                        for (int index : selectedIndices) {
                            Course prereqCourse = existingCourses.get(index);
                            CourseDB.addPrerequisite(newCourse.getCourseId(), prereqCourse.getCourseId());
                        }
                    }
                }
                
                MessageDialog.showSuccess(this, message);
                loadCourses(model);
                dialog.dispose();
            } else {
                MessageDialog.showError(this, message);
            }
        });
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private JPanel createManageSectionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("🏫 Manage Sections");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Course", "Section", "Semester", "Year", 
                           "Schedule", "Room", "Capacity", "Enrolled", "Instructors"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = createStyledTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        loadSections(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton addSectionButton = createSuccessButton("➕ Add Section");
        addSectionButton.addActionListener(e -> showAddSectionDialog(model));
        
        JButton assignInstructorButton = createPrimaryButton("👨‍🏫 Assign Instructor");
        assignInstructorButton.addActionListener(e -> showAssignInstructorDialog(table, model));
        
        JButton refreshButton = createSecondaryButton("🔄 Refresh");
        refreshButton.addActionListener(e -> loadSections(model));
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(assignInstructorButton);
        buttonPanel.add(addSectionButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadSections(DefaultTableModel model) {
        model.setRowCount(0);
        List<Section> sections = AdminService.getAllSections();
        
        for (Section section : sections) {
            model.addRow(new Object[]{
                section.getSectionId(),
                section.getCourseCode(),
                section.getSectionName(),
                section.getSemester(),
                section.getYear(),
                section.getDayTime(),
                section.getRoom(),
                section.getCapacity(),
                section.getEnrolledCount(),
                section.getInstructorNames()
            });
        }
    }
    
    private void showAddSectionDialog(DefaultTableModel model) {
        List<Course> courses = AdminService.getAllCourses();
        if (courses.isEmpty()) {
            MessageDialog.showError(this, "No courses available. Please create a course first!");
            return;
        }
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Section", true);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JLabel titleLabel = new JLabel("🏫 Add New Section");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_BG);
        
        JComboBox<String> courseCombo = new JComboBox<>();
        for (Course c : courses) {
            courseCombo.addItem(c.getCode() + " - " + c.getTitle());
        }
        styleComboBox(courseCombo);
        
        JTextField sectionNameField = createFormTextField();
        JComboBox<String> semesterCombo = new JComboBox<>(new String[]{"FALL", "SPRING", "SUMMER"});
        styleComboBox(semesterCombo);
        JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(2025, 2020, 2030, 1));
        styleSpinner(yearSpinner);
        JTextField dayTimeField = createFormTextField();
        JTextField roomField = createFormTextField();
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(40, 1, 200, 5));
        styleSpinner(capacitySpinner);
        
        addFormField(formPanel, "Course", courseCombo);
        addFormField(formPanel, "Section Name", sectionNameField);
        addFormField(formPanel, "Semester", semesterCombo);
        addFormField(formPanel, "Year", yearSpinner);
        addFormField(formPanel, "Day/Time", dayTimeField);
        addFormField(formPanel, "Room", roomField);
        addFormField(formPanel, "Capacity", capacitySpinner);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        JButton cancelButton = createSecondaryButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        
        JButton saveButton = createPrimaryButton("💾 Save Section");
        saveButton.addActionListener(e -> {
            String sectionName = sectionNameField.getText().trim();
            String dayTime = dayTimeField.getText().trim();
            String room = roomField.getText().trim();
            
            if (sectionName.isEmpty() || dayTime.isEmpty() || room.isEmpty()) {
                MessageDialog.showError(this, "Section name, day/time, and room are required!");
                return;
            }
            
            int selectedCourseIndex = courseCombo.getSelectedIndex();
            if (selectedCourseIndex < 0) {
                MessageDialog.showError(this, "Please select a course!");
                return;
            }
            
            Course selectedCourse = courses.get(selectedCourseIndex);
            
            String message = AdminService.createSection(
                selectedCourse.getCourseId(),
                sectionName,
                (String) semesterCombo.getSelectedItem(),
                (Integer) yearSpinner.getValue(),
                dayTime,
                room,
                (Integer) capacitySpinner.getValue()
            );
            
            if (message.contains("success")) {
                MessageDialog.showSuccess(this, message);
                loadSections(model);
                dialog.dispose();
            } else {
                MessageDialog.showError(this, message);
            }
        });
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showAssignInstructorDialog(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            MessageDialog.showWarning(this, "Please select a section first!");
            return;
        }
        
        int sectionId = (Integer) table.getValueAt(selectedRow, 0);
        String courseName = (String) table.getValueAt(selectedRow, 1);
        String sectionName = (String) table.getValueAt(selectedRow, 2);
        
        List<Instructor> instructors = AdminService.getAllInstructors();
        if (instructors.isEmpty()) {
            MessageDialog.showError(this, "No instructors available. Please add instructors first!");
            return;
        }
        
        String[] instructorNames = new String[instructors.size()];
        for (int i = 0; i < instructors.size(); i++) {
            instructorNames[i] = instructors.get(i).getFullName() + 
                               " (" + instructors.get(i).getDepartment() + ")";
        }
        
        String selected = (String) JOptionPane.showInputDialog(
            this,
            "Assign instructor to: " + courseName + " Section " + sectionName,
            "Assign Instructor",
            JOptionPane.QUESTION_MESSAGE,
            null,
            instructorNames,
            instructorNames[0]
        );
        
        if (selected != null) {
            int instructorIndex = -1;
            for (int i = 0; i < instructorNames.length; i++) {
                if (instructorNames[i].equals(selected)) {
                    instructorIndex = i;
                    break;
                }
            }
            
            if (instructorIndex >= 0) {
                Instructor selectedInstructor = instructors.get(instructorIndex);
                
                String result = AdminService.assignInstructorToSection(
                    sectionId, 
                    selectedInstructor.getInstructorId()
                );
                
                if (result.contains("success")) {
                    MessageDialog.showSuccess(this, result);
                    loadSections(model);
                } else {
                    MessageDialog.showError(this, result);
                }
            }
        }
    }
    
    private JPanel createSystemSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("⚙️ System Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        JPanel maintenancePanel = createSettingCard(
            "🔧 Maintenance Mode",
            "When enabled, students and instructors can only VIEW data.\nThey cannot make any changes (register, drop, enter grades, etc.).\nAdmins retain full control during maintenance mode."
        );
        
        JLabel maintenanceStatusLabel = new JLabel();
        updateMaintenanceStatus(maintenanceStatusLabel);
        maintenanceStatusLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        JButton toggleMaintenanceButton = createWarningButton("Toggle Maintenance Mode");
        toggleMaintenanceButton.addActionListener(e -> {
            boolean currentStatus = ValidationService.isMaintenanceModeActive();
            String result = AdminService.toggleMaintenanceMode(!currentStatus);
            MessageDialog.showInfo(this, result);
            updateMaintenanceStatus(maintenanceStatusLabel);
        });
        
        JPanel maintenanceControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        maintenanceControlPanel.setBackground(CARD_BG);
        maintenanceControlPanel.add(maintenanceStatusLabel);
        maintenanceControlPanel.add(toggleMaintenanceButton);
        
        maintenancePanel.add(maintenanceControlPanel);
        contentPanel.add(maintenancePanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JPanel deadlinePanel = createSettingCard(
            "📅 Drop Deadline",
            "Global deadline for students to drop courses.\nAfter this date, drop requests will be blocked."
        );
        
        JPanel deadlineControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        deadlineControlPanel.setBackground(CARD_BG);
        
        JTextField deadlineField = new JTextField(15);
        deadlineField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        deadlineField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        deadlineField.setToolTipText("Format: YYYY-MM-DD");
        
        JButton updateDeadlineButton = createPrimaryButton("Update Deadline");
        updateDeadlineButton.addActionListener(e -> {
            String deadline = deadlineField.getText().trim();
            if (deadline.isEmpty()) {
                MessageDialog.showError(this, "Please enter a date!");
                return;
            }
            
            if (!deadline.matches("\\d{4}-\\d{2}-\\d{2}")) {
                MessageDialog.showError(this, "Invalid date format! Use YYYY-MM-DD");
                return;
            }
            
            String result = AdminService.updateDropDeadline(deadline);
            if (result.contains("success")) {
                MessageDialog.showSuccess(this, result);
            } else {
                MessageDialog.showError(this, result);
            }
        });
        
        deadlineControlPanel.add(deadlineField);
        deadlineControlPanel.add(updateDeadlineButton);
        
        deadlinePanel.add(deadlineControlPanel);
        contentPanel.add(deadlinePanel);
        
        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createSettingCard(String title, String description) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 227), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea descArea = new JTextArea(description);
        descArea.setEditable(false);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descArea.setForeground(new Color(127, 140, 141));
        descArea.setBackground(CARD_BG);
        descArea.setBorder(new EmptyBorder(5, 0, 10, 0));
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        card.add(titleLabel);
        card.add(descArea);
        
        return card;
    }
    
    private void updateMaintenanceStatus(JLabel label) {
        boolean isOn = ValidationService.isMaintenanceModeActive();
        label.setText(isOn ? "Status: ON (View Only)" : "Status: OFF (Normal)");
        label.setForeground(isOn ? DANGER_COLOR : SUCCESS_COLOR);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }
    
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 225, 227));
        table.setSelectionBackground(new Color(174, 214, 241));
        table.setSelectionForeground(TEXT_COLOR);
        table.setBackground(CARD_BG);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        
        return table;
    }
    
    private JTextField createFormTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    new EmptyBorder(7, 11, 7, 11)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
        
        return field;
    }
    
    private JPasswordField createFormPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    new EmptyBorder(7, 11, 7, 11)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
        
        return field;
    }
    
    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spinner.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        spinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) editor).getTextField().setBorder(new EmptyBorder(5, 10, 5, 10));
        }
    }
    
    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setBackground(CARD_BG);
        comboBox.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }
    
    private void addFormField(JPanel panel, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_COLOR);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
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
    
    private JButton createWarningButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(WARNING_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(WARNING_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(WARNING_COLOR);
            }
        });
        
        return button;
    }
}