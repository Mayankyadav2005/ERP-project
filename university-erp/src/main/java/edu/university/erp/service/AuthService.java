package edu.university.erp.service;

import edu.university.erp.database.AuthDB;
import edu.university.erp.database.InstructorDB;
import edu.university.erp.database.StudentDB;
import edu.university.erp.model.Role;
import edu.university.erp.model.User;
import edu.university.erp.util.Constants;

/**
 * Service for authentication operations
 * Handles login, logout, and password changes
 */
public class AuthService {
    
    /**
     * Login with username and password
     * @return Success message or error message
     */
    public static String login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return "Username cannot be empty";
        }
        
        if (password == null || password.isEmpty()) {
            return "Password cannot be empty";
        }
        
        // Authenticate user
        User user = AuthDB.authenticate(username, password);
        
        if (user == null) {
            return Constants.MSG_LOGIN_FAILED;
        }
        
        // Set user in session
        SessionManager session = SessionManager.getInstance();
        session.setCurrentUser(user);
        
        // Load user profile based on role
        if (user.getRole() == Role.STUDENT) {
            session.setCurrentStudent(StudentDB.getStudentByUserId(user.getUserId()));
        } else if (user.getRole() == Role.INSTRUCTOR) {
            session.setCurrentInstructor(InstructorDB.getInstructorByUserId(user.getUserId()));
        }
        
        return Constants.MSG_LOGIN_SUCCESS;
    }
    
    /**
     * Logout current user
     */
    public static void logout() {
        SessionManager.getInstance().clearSession();
    }
    
    /**
     * Change password for current user
     */
    public static String changePassword(String oldPassword, String newPassword, String confirmPassword) {
        SessionManager session = SessionManager.getInstance();
        
        if (!session.isLoggedIn()) {
            return "No user logged in";
        }
        
        // Validate inputs
        if (oldPassword == null || oldPassword.isEmpty()) {
            return "Old password cannot be empty";
        }
        
        if (newPassword == null || newPassword.isEmpty()) {
            return "New password cannot be empty";
        }
        
        if (newPassword.length() < 6) {
            return "New password must be at least 6 characters";
        }
        
        if (!newPassword.equals(confirmPassword)) {
            return "New passwords do not match";
        }
        
        if (oldPassword.equals(newPassword)) {
            return "New password must be different from old password";
        }
        
        // Change password
        boolean success = AuthDB.changePassword(session.getCurrentUserId(), oldPassword, newPassword);
        
        if (success) {
            return "Password changed successfully";
        } else {
            return "Password change failed. Old password may be incorrect.";
        }
    }
}
