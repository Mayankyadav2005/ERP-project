package edu.university.erp.database;

import edu.university.erp.model.Instructor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for Instructor operations in ERP DB
 */
public class InstructorDB {
    
    /**
     * Create a new instructor profile
     */
    public static boolean createInstructor(Instructor instructor) {
        String sql = "INSERT INTO instructors (user_id, first_name, last_name, email, department) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, instructor.getUserId());
            stmt.setString(2, instructor.getFirstName());
            stmt.setString(3, instructor.getLastName());
            stmt.setString(4, instructor.getEmail());
            stmt.setString(5, instructor.getDepartment());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    instructor.setInstructorId(rs.getInt(1));
                    return true;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating instructor: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get instructor by user_id
     */
    public static Instructor getInstructorByUserId(int userId) {
        String sql = "SELECT * FROM instructors WHERE user_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractInstructorFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching instructor: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get instructor by instructor_id
     */
    public static Instructor getInstructorById(int instructorId) {
        String sql = "SELECT * FROM instructors WHERE instructor_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractInstructorFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching instructor: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all instructors
     */
    public static List<Instructor> getAllInstructors() {
        List<Instructor> instructors = new ArrayList<>();
        String sql = "SELECT * FROM instructors ORDER BY last_name, first_name";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                instructors.add(extractInstructorFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching instructors: " + e.getMessage());
        }
        
        return instructors;
    }
    
    /**
     * Update instructor information
     */
    public static boolean updateInstructor(Instructor instructor) {
        String sql = "UPDATE instructors SET first_name = ?, last_name = ?, email = ?, department = ? " +
                     "WHERE instructor_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, instructor.getFirstName());
            stmt.setString(2, instructor.getLastName());
            stmt.setString(3, instructor.getEmail());
            stmt.setString(4, instructor.getDepartment());
            stmt.setInt(5, instructor.getInstructorId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating instructor: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Extract Instructor object from ResultSet
     */
    private static Instructor extractInstructorFromResultSet(ResultSet rs) throws SQLException {
        Instructor instructor = new Instructor();
        instructor.setInstructorId(rs.getInt("instructor_id"));
        instructor.setUserId(rs.getInt("user_id"));
        instructor.setFirstName(rs.getString("first_name"));
        instructor.setLastName(rs.getString("last_name"));
        instructor.setEmail(rs.getString("email"));
        instructor.setDepartment(rs.getString("department"));
        return instructor;
    }
}
