package edu.university.erp.service;

import edu.university.erp.database.*;
import edu.university.erp.model.*;

import java.util.List;

/**
 * Service for admin operations
 * Handles user management, course/section creation, and system settings
 */
public class AdminService {
    
    /**
     * Create a new student user
     */
    public static String createStudent(String username, String password, String rollNo, 
                                      String firstName, String lastName, String email, 
                                      String program, int year) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        // Check if username exists
        if (AuthDB.usernameExists(username)) {
            return "Username already exists";
        }
        
        // Check if roll number exists
        if (StudentDB.rollNoExists(rollNo)) {
            return "Roll number already exists";
        }
        
        // Create user in Auth DB
        int userId = AuthDB.createUser(username, password, Role.STUDENT);
        if (userId == -1) {
            return "Failed to create user account";
        }
        
        // Create student profile in ERP DB
        Student student = new Student(userId, rollNo, firstName, lastName, program, year);
        student.setEmail(email);
        
        boolean success = StudentDB.createStudent(student);
        if (success) {
            return "Student created successfully";
        } else {
            return "Failed to create student profile";
        }
    }
    
    /**
     * Create a new instructor user
     */
    public static String createInstructor(String username, String password, String firstName, 
                                         String lastName, String email, String department) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        // Check if username exists
        if (AuthDB.usernameExists(username)) {
            return "Username already exists";
        }
        
        // Create user in Auth DB
        int userId = AuthDB.createUser(username, password, Role.INSTRUCTOR);
        if (userId == -1) {
            return "Failed to create user account";
        }
        
        // Create instructor profile in ERP DB
        Instructor instructor = new Instructor(userId, firstName, lastName, department);
        instructor.setEmail(email);
        
        boolean success = InstructorDB.createInstructor(instructor);
        if (success) {
            return "Instructor created successfully";
        } else {
            return "Failed to create instructor profile";
        }
    }
    
    /**
     * Create a new admin user
     */
    public static String createAdmin(String username, String password) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        // Check if username exists
        if (AuthDB.usernameExists(username)) {
            return "Username already exists";
        }
        
        // Create admin user in Auth DB
        int userId = AuthDB.createUser(username, password, Role.ADMIN);
        if (userId != -1) {
            return "Admin created successfully";
        } else {
            return "Failed to create admin account";
        }
    }
    
    /**
     * Create a new course
     */
    public static String createCourse(String code, String title, int credits, String description,
                                     int weightQuiz, int weightMidterm, int weightEndsem) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        // Validate weights sum to 100
        if (weightQuiz + weightMidterm + weightEndsem != 100) {
            return "Grade weights must sum to 100";
        }
        
        // Check if course code exists
        if (CourseDB.courseCodeExists(code)) {
            return "Course code already exists";
        }
        
        // Create course
        Course course = new Course(code, title, credits, weightQuiz, weightMidterm, weightEndsem);
        course.setDescription(description);
        
        boolean success = CourseDB.createCourse(course);
        if (success) {
            return "Course created successfully";
        } else {
            return "Failed to create course";
        }
    }
    
    /**
     * Create a new section
     */
    public static String createSection(int courseId, String sectionName, String semester, 
                                      int year, String dayTime, String room, int capacity) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        // Validate capacity
        if (capacity <= 0) {
            return "Capacity must be greater than 0";
        }
        
        // Create section
        Section section = new Section(courseId, sectionName, semester, year, dayTime, room, capacity);
        
        boolean success = SectionDB.createSection(section);
        if (success) {
            return "Section created successfully (ID: " + section.getSectionId() + ")";
        } else {
            return "Failed to create section";
        }
    }
    
    /**
     * Assign instructor to a section
     */
    public static String assignInstructorToSection(int sectionId, int instructorId) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        // Assign instructor
        boolean success = SectionDB.assignInstructor(sectionId, instructorId);
        if (success) {
            return "Instructor assigned successfully";
        } else {
            return "Failed to assign instructor (may already be assigned)";
        }
    }
    
    /**
     * Toggle maintenance mode
     */
    public static String toggleMaintenanceMode(boolean enabled) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        boolean success = SettingsDB.setMaintenanceMode(enabled);
        if (success) {
            return "Maintenance mode " + (enabled ? "enabled" : "disabled");
        } else {
            return "Failed to toggle maintenance mode";
        }
    }
    
    /**
     * Update drop deadline
     */
    public static String updateDropDeadline(String deadline) {
        // Validate admin access
        String validation = ValidationService.validateAdminAction();
        if (validation != null) {
            return validation;
        }
        
        boolean success = SettingsDB.setDropDeadline(deadline);
        if (success) {
            return "Drop deadline updated successfully";
        } else {
            return "Failed to update drop deadline";
        }
    }
    
    /**
     * Get all students
     */
    public static List<Student> getAllStudents() {
        return StudentDB.getAllStudents();
    }
    
    /**
     * Get all instructors
     */
    public static List<Instructor> getAllInstructors() {
        return InstructorDB.getAllInstructors();
    }
    
    /**
     * Get all courses
     */
    public static List<Course> getAllCourses() {
        return CourseDB.getAllCourses();
    }
    
    /**
     * Get all sections
     */
    public static List<Section> getAllSections() {
        return SectionDB.getAllSections();
    }
}
