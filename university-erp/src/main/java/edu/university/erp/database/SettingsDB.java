package edu.university.erp.database;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Data access object for Settings operations in ERP DB
 * Handles system-wide configuration like maintenance mode and deadlines
 */
public class SettingsDB {
    
    /**
     * Get a setting value by key
     */
    public static String getSetting(String key) {
        String sql = "SELECT setting_value FROM settings WHERE setting_key = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, key);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("setting_value");
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching setting: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Update a setting value
     */
    public static boolean updateSetting(String key, String value) {
        String sql = "UPDATE settings SET setting_value = ?, updated_at = CURRENT_TIMESTAMP WHERE setting_key = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, value);
            stmt.setString(2, key);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating setting: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get all settings as a map
     */
    public static Map<String, String> getAllSettings() {
        Map<String, String> settings = new HashMap<>();
        String sql = "SELECT setting_key, setting_value FROM settings";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                settings.put(rs.getString("setting_key"), rs.getString("setting_value"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching settings: " + e.getMessage());
        }
        
        return settings;
    }
    
    /**
     * Check if maintenance mode is ON
     */
    public static boolean isMaintenanceModeOn() {
        String value = getSetting("maintenance_mode");
        return "true".equalsIgnoreCase(value);
    }
    
    /**
     * Toggle maintenance mode
     */
    public static boolean setMaintenanceMode(boolean enabled) {
        return updateSetting("maintenance_mode", enabled ? "true" : "false");
    }
    
    /**
     * Get drop deadline as string (YYYY-MM-DD)
     */
    public static String getDropDeadline() {
        return getSetting("drop_deadline");
    }
    
    /**
     * Set drop deadline
     */
    public static boolean setDropDeadline(String deadline) {
        return updateSetting("drop_deadline", deadline);
    }
    
    /**
     * Get current semester
     */
    public static String getCurrentSemester() {
        return getSetting("current_semester");
    }
    
    /**
     * Get current year
     */
    public static int getCurrentYear() {
        String year = getSetting("current_year");
        try {
            return Integer.parseInt(year);
        } catch (NumberFormatException e) {
            return java.time.Year.now().getValue();
        }
    }
}
