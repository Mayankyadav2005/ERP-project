package edu.university.erp.service;

import edu.university.erp.database.CourseDB;
import edu.university.erp.database.EnrollmentDB;
import edu.university.erp.database.SectionDB;
import edu.university.erp.database.SettingsDB;
import edu.university.erp.model.Role;
import edu.university.erp.model.Section;
import edu.university.erp.util.Constants;

import java.time.LocalDate;
import java.util.List;

/**
 * Service for validation and access control
 * Checks permissions, maintenance mode, capacity, deadlines, prerequisites
 */
public class ValidationService {
    
    /**
     * Check if maintenance mode is active
     */
    public static boolean isMaintenanceModeActive() {
        return SettingsDB.isMaintenanceModeOn();
    }
    
    /**
     * Check if user can make changes (not in maintenance mode or is admin)
     */
    public static String checkMaintenanceMode() {
        SessionManager session = SessionManager.getInstance();
        
        if (!session.isLoggedIn()) {
            return Constants.MSG_ACCESS_DENIED;
        }
        
        // Admin can always make changes
        if (session.getCurrentUser().getRole() == Role.ADMIN) {
            return null; // No error
        }
        
        // Check maintenance mode for students and instructors
        if (isMaintenanceModeActive()) {
            return Constants.MSG_MAINTENANCE_MODE;
        }
        
        return null; // No error
    }
    
    /**
     * Check if user has permission for a specific role
     */
    public static boolean hasRole(Role requiredRole) {
        SessionManager session = SessionManager.getInstance();
        return session.isLoggedIn() && session.getCurrentUser().getRole() == requiredRole;
    }
    
    /**
     * Check if instructor teaches a specific section
     */
    public static boolean instructorTeachesSection(int instructorId, int sectionId) {
        return SectionDB.isInstructorAssignedToSection(instructorId, sectionId);
    }
    
    /**
     * Check if section has available seats
     */
    public static boolean sectionHasSeats(int sectionId) {
        Section section = SectionDB.getSectionById(sectionId);
        return section != null && !section.isFull();
    }
    
    /**
     * Check if student is already enrolled in a section
     */
    public static boolean isAlreadyEnrolled(int studentId, int sectionId) {
        return EnrollmentDB.enrollmentExists(studentId, sectionId);
    }
    
    /**
     * Check if drop deadline has passed
     */
    public static boolean isBeforeDropDeadline() {
        String deadlineStr = SettingsDB.getDropDeadline();
        
        if (deadlineStr == null) {
            return true; // No deadline set, allow drops
        }
        
        try {
            LocalDate deadline = LocalDate.parse(deadlineStr);
            return LocalDate.now().isBefore(deadline) || LocalDate.now().isEqual(deadline);
        } catch (Exception e) {
            return true; // If parsing fails, allow drops
        }
    }
    
    /**
     * Check if student has completed prerequisites for a course
     * Simple prerequisite checking: student must have completed all prerequisite courses
     */
    public static boolean hasCompletedPrerequisites(int studentId, int courseId) {
        // Get prerequisites for the course
        List<Integer> prerequisites = CourseDB.getPrerequisites(courseId);
        
        if (prerequisites.isEmpty()) {
            return true; // No prerequisites
        }
        
        // Get completed courses for the student
        List<Integer> completedCourses = EnrollmentDB.getCompletedCourseIds(studentId);
        
        // Check if all prerequisites are completed
        return completedCourses.containsAll(prerequisites);
    }
    
    /**
     * Validate course registration
     * Returns error message if validation fails, null if success
     */
    public static String validateRegistration(int studentId, int sectionId) {
        // Check maintenance mode
        String maintenanceCheck = checkMaintenanceMode();
        if (maintenanceCheck != null) {
            return maintenanceCheck;
        }
        
        // Check if already enrolled
        if (isAlreadyEnrolled(studentId, sectionId)) {
            return Constants.MSG_ALREADY_REGISTERED;
        }
        
        // Check if section has seats
        if (!sectionHasSeats(sectionId)) {
            return Constants.MSG_SECTION_FULL;
        }
        
        // Check prerequisites
        Section section = SectionDB.getSectionById(sectionId);
        if (section != null && !hasCompletedPrerequisites(studentId, section.getCourseId())) {
            return Constants.MSG_PREREQUISITE_NOT_MET;
        }
        
        return null; // All validations passed
    }
    
    /**
     * Validate section drop
     * Returns error message if validation fails, null if success
     */
    public static String validateDrop() {
        // Check maintenance mode
        String maintenanceCheck = checkMaintenanceMode();
        if (maintenanceCheck != null) {
            return maintenanceCheck;
        }
        
        // Check deadline
        if (!isBeforeDropDeadline()) {
            return Constants.MSG_DROP_DEADLINE_PASSED;
        }
        
        return null; // All validations passed
    }
    
    /**
     * Validate instructor access to section grades
     */
    public static String validateInstructorAccess(int instructorId, int sectionId) {
        // Check maintenance mode
        String maintenanceCheck = checkMaintenanceMode();
        if (maintenanceCheck != null) {
            return maintenanceCheck;
        }
        
        // Check if instructor teaches this section
        if (!instructorTeachesSection(instructorId, sectionId)) {
            return "You do not teach this section";
        }
        
        return null; // Validation passed
    }
    
    /**
     * Validate admin action
     */
    public static String validateAdminAction() {
        if (!hasRole(Role.ADMIN)) {
            return Constants.MSG_ACCESS_DENIED;
        }
        return null; // Validation passed
    }
}
