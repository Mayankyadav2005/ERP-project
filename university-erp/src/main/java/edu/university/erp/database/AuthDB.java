package edu.university.erp.database;

import edu.university.erp.model.Role;
import edu.university.erp.model.User;
import edu.university.erp.model.UserStatus;
import edu.university.erp.util.Constants;
import edu.university.erp.util.PasswordHasher;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data access object for Auth DB operations
 * Handles user authentication, password management, and login attempts
 */
public class AuthDB {
    
    /**
     * Authenticate user with username and password
     * @return User object if authentication successful, null otherwise
     */
    public static User authenticate(String username, String password) {
        String sql = "SELECT user_id, username, role, status, password_hash, failed_login_attempts " +
                     "FROM users_auth WHERE username = ?";
        
        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String passwordHash = rs.getString("password_hash");
                UserStatus status = UserStatus.fromString(rs.getString("status"));
                int failedAttempts = rs.getInt("failed_login_attempts");
                int userId = rs.getInt("user_id");
                
                // DEBUG OUTPUT
                System.out.println("=== LOGIN ATTEMPT DEBUG ===");
                System.out.println("Username: " + username);
                System.out.println("User ID: " + userId);
                System.out.println("Status: " + status);
                System.out.println("Failed attempts: " + failedAttempts);
                System.out.println("Password hash from DB: " + passwordHash);
                System.out.println("Password entered length: " + password.length());
                
                // Check if account is locked
                if (status == UserStatus.LOCKED) {
                    System.out.println("Account is LOCKED");
                    return null;
                }
                
                // Check if account is locked due to failed attempts
                if (failedAttempts >= Constants.MAX_FAILED_LOGIN_ATTEMPTS) {
                    System.out.println("Too many failed attempts, locking account");
                    lockAccount(userId);
                    return null;
                }
                
                // Verify password
                boolean passwordMatch = PasswordHasher.verifyPassword(password, passwordHash);
                // boolean passwordMatch = true;
                System.out.println("Password verification result: " + passwordMatch);
                System.out.println("========================\n");
                
                if (passwordMatch) {
                    // Reset failed attempts and update last login
                    resetFailedAttempts(userId);
                    updateLastLogin(userId);
                    
                    // Create and return User object
                    User user = new User();
                    user.setUserId(userId);
                    user.setUsername(rs.getString("username"));
                    user.setRole(Role.fromString(rs.getString("role")));
                    user.setStatus(status);
                    return user;
                } else {
                    // Increment failed attempts
                    incrementFailedAttempts(userId);
                    System.out.println("Password mismatch - incrementing failed attempts");
                    return null;
                }
            } else {
                System.out.println("User not found: " + username);
            }
            
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Create a new user in Auth DB
     * @return Generated user_id, or -1 if failed
     */
    public static int createUser(String username, String password, Role role) {
        String sql = "INSERT INTO users_auth (username, password_hash, role, status) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, username);
            stmt.setString(2, PasswordHasher.hashPassword(password));
            stmt.setString(3, role.name());
            stmt.setString(4, UserStatus.ACTIVE.name());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return -1;
    }
    
    /**
     * Change user password
     */
    public static boolean changePassword(int userId, String oldPassword, String newPassword) {
        // First verify old password
        String selectSql = "SELECT password_hash FROM users_auth WHERE user_id = ?";
        String updateSql = "UPDATE users_auth SET password_hash = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseManager.getAuthConnection()) {
            
            // Verify old password
            try (PreparedStatement stmt = conn.prepareStatement(selectSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    String currentHash = rs.getString("password_hash");
                    if (!PasswordHasher.verifyPassword(oldPassword, currentHash)) {
                        return false; // Old password doesn't match
                    }
                } else {
                    return false; // User not found
                }
            }
            
            // Update to new password
            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setString(1, PasswordHasher.hashPassword(newPassword));
                stmt.setInt(2, userId);
                return stmt.executeUpdate() > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error changing password: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Check if username already exists
     */
    public static boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users_auth WHERE username = ?";
        
        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Increment failed login attempts
     */
    private static void incrementFailedAttempts(int userId) {
        String sql = "UPDATE users_auth SET failed_login_attempts = failed_login_attempts + 1 WHERE user_id = ?";
        
        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error incrementing failed attempts: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Reset failed login attempts to 0
     */
    private static void resetFailedAttempts(int userId) {
        String sql = "UPDATE users_auth SET failed_login_attempts = 0 WHERE user_id = ?";
        
        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error resetting failed attempts: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Lock user account
     */
    private static void lockAccount(int userId) {
        String sql = "UPDATE users_auth SET status = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, UserStatus.LOCKED.name());
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error locking account: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Update last login timestamp
     */
    private static void updateLastLogin(int userId) {
        String sql = "UPDATE users_auth SET last_login = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
