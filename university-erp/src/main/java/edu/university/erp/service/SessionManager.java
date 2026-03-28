package edu.university.erp.service;

import edu.university.erp.model.Instructor;
import edu.university.erp.model.Student;
import edu.university.erp.model.User;

/**
 * Singleton class to manage current user session
 * Stores logged-in user information and their profile
 */
public class SessionManager {
    
    private static SessionManager instance;
    
    private User currentUser;
    private Student currentStudent;
    private Instructor currentInstructor;
    
    private SessionManager() {
        // Private constructor for singleton
    }
    
    /**
     * Get singleton instance
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    /**
     * Set current logged-in user
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    /**
     * Get current logged-in user
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Set current student profile (if user is a student)
     */
    public void setCurrentStudent(Student student) {
        this.currentStudent = student;
    }
    
    /**
     * Get current student profile
     */
    public Student getCurrentStudent() {
        return currentStudent;
    }
    
    /**
     * Set current instructor profile (if user is an instructor)
     */
    public void setCurrentInstructor(Instructor instructor) {
        this.currentInstructor = instructor;
    }
    
    /**
     * Get current instructor profile
     */
    public Instructor getCurrentInstructor() {
        return currentInstructor;
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Clear session (logout)
     */
    public void clearSession() {
        currentUser = null;
        currentStudent = null;
        currentInstructor = null;
    }
    
    /**
     * Get user ID of current user
     */
    public int getCurrentUserId() {
        return currentUser != null ? currentUser.getUserId() : -1;
    }
    
    /**
     * Get username of current user
     */
    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }
}
