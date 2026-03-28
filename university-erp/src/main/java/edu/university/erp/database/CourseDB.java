package edu.university.erp.database;

import edu.university.erp.model.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for Course operations in ERP DB
 */
public class CourseDB {
    
    /**
     * Create a new course
     */
    public static boolean createCourse(Course course) {
        String sql = "INSERT INTO courses (code, title, credits, description, weight_quiz, weight_midterm, weight_endsem) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, course.getCode());
            stmt.setString(2, course.getTitle());
            stmt.setInt(3, course.getCredits());
            stmt.setString(4, course.getDescription());
            stmt.setInt(5, course.getWeightQuiz());
            stmt.setInt(6, course.getWeightMidterm());
            stmt.setInt(7, course.getWeightEndsem());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    course.setCourseId(rs.getInt(1));
                    return true;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating course: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get course by ID
     */
    public static Course getCourseById(int courseId) {
        String sql = "SELECT * FROM courses WHERE course_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractCourseFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching course: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get course by code
     */
    public static Course getCourseByCode(String code) {
        String sql = "SELECT * FROM courses WHERE code = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractCourseFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching course: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all courses
     */
    public static List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY code";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching courses: " + e.getMessage());
        }
        
        return courses;
    }
    
    /**
     * Check if course code already exists
     */
    public static boolean courseCodeExists(String code) {
        String sql = "SELECT COUNT(*) FROM courses WHERE code = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking course code: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Add prerequisite for a course
     */
    public static boolean addPrerequisite(int courseId, int prerequisiteCourseId) {
        String sql = "INSERT INTO course_prerequisites (course_id, prerequisite_course_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, courseId);
            stmt.setInt(2, prerequisiteCourseId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding prerequisite: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get prerequisite course IDs for a course
     */
    public static List<Integer> getPrerequisites(int courseId) {
        List<Integer> prerequisites = new ArrayList<>();
        String sql = "SELECT prerequisite_course_id FROM course_prerequisites WHERE course_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                prerequisites.add(rs.getInt("prerequisite_course_id"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching prerequisites: " + e.getMessage());
        }
        
        return prerequisites;
    }
    
    /**
     * Extract Course object from ResultSet
     */
    private static Course extractCourseFromResultSet(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setCourseId(rs.getInt("course_id"));
        course.setCode(rs.getString("code"));
        course.setTitle(rs.getString("title"));
        course.setCredits(rs.getInt("credits"));
        course.setDescription(rs.getString("description"));
        course.setWeightQuiz(rs.getInt("weight_quiz"));
        course.setWeightMidterm(rs.getInt("weight_midterm"));
        course.setWeightEndsem(rs.getInt("weight_endsem"));
        return course;
    }
}
