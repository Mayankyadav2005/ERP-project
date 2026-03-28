package edu.university.erp.util;

/**
 * Application-wide constants
 */
public class Constants {
    // Application Info
    public static final String APP_NAME = "University ERP System";
    public static final String APP_VERSION = "1.0.0";
    
    // Database Names
    public static final String AUTH_DB = "auth_db";
    public static final String ERP_DB = "erp_db";
    
    // Settings Keys
    public static final String SETTING_MAINTENANCE_MODE = "maintenance_mode";
    public static final String SETTING_DROP_DEADLINE = "drop_deadline";
    public static final String SETTING_CURRENT_SEMESTER = "current_semester";
    public static final String SETTING_CURRENT_YEAR = "current_year";
    
    // Grade Components
    public static final String GRADE_QUIZ = "QUIZ";
    public static final String GRADE_MIDTERM = "MIDTERM";
    public static final String GRADE_ENDSEM = "ENDSEM";
    
    // Failed Login Attempts Limit
    public static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
    
    // UI Messages
    public static final String MSG_LOGIN_SUCCESS = "Login successful!";
    public static final String MSG_LOGIN_FAILED = "Incorrect username or password";
    public static final String MSG_ACCOUNT_LOCKED = "Account locked due to multiple failed login attempts. Contact admin.";
    public static final String MSG_REGISTRATION_SUCCESS = "Successfully registered for the section";
    public static final String MSG_REGISTRATION_FAILED = "Registration failed";
    public static final String MSG_SECTION_FULL = "Section is full";
    public static final String MSG_ALREADY_REGISTERED = "You are already registered for this section";
    public static final String MSG_DROP_SUCCESS = "Successfully dropped the section";
    public static final String MSG_DROP_FAILED = "Drop failed";
    public static final String MSG_DROP_DEADLINE_PASSED = "Cannot drop: deadline has passed";
    public static final String MSG_MAINTENANCE_MODE = "System is in maintenance mode. Changes are not allowed.";
    public static final String MSG_ACCESS_DENIED = "Access denied";
    public static final String MSG_PREREQUISITE_NOT_MET = "Prerequisite course not completed";
    
    private Constants() {
        // Prevent instantiation
    }
}
