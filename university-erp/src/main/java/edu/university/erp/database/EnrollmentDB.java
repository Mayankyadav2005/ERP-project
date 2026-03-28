package edu.university.erp.database;

import edu.university.erp.model.Enrollment;
import edu.university.erp.model.EnrollmentStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for Enrollment operations in ERP DB
 * Handles student enrollments with duplicate prevention
 */
public class EnrollmentDB {
    
    /**
     * Create a new enrollment (register student for section)
     */
    public static boolean createEnrollment(Enrollment enrollment) {
        // Check for duplicate enrollment first
        if (enrollmentExists(enrollment.getStudentId(), enrollment.getSectionId())) {
            return false;
        }
        
        String sql = "INSERT INTO enrollments (student_id, section_id, enrollment_date, status) " +
                     "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, enrollment.getStudentId());
            stmt.setInt(2, enrollment.getSectionId());
            stmt.setDate(3, Date.valueOf(enrollment.getEnrollmentDate()));
            stmt.setString(4, enrollment.getStatus().name());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    enrollment.setEnrollmentId(rs.getInt(1));
                    // Increment section enrolled count
                    SectionDB.incrementEnrolledCount(enrollment.getSectionId());
                    return true;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating enrollment: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Check if enrollment already exists (prevent duplicates)
     */
    public static boolean enrollmentExists(int studentId, int sectionId) {
        String sql = "SELECT COUNT(*) FROM enrollments " +
                     "WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking enrollment: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Drop a section (mark as DROPPED)
     */
    public static boolean dropEnrollment(int enrollmentId) {
        String sql = "UPDATE enrollments SET status = ?, dropped_date = ? WHERE enrollment_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, EnrollmentStatus.DROPPED.name());
            stmt.setDate(2, Date.valueOf(LocalDate.now()));
            stmt.setInt(3, enrollmentId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get section ID and decrement count
                Enrollment enrollment = getEnrollmentById(enrollmentId);
                if (enrollment != null) {
                    SectionDB.decrementEnrolledCount(enrollment.getSectionId());
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error dropping enrollment: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get enrollment by ID
     */
    public static Enrollment getEnrollmentById(int enrollmentId) {
        String sql = "SELECT e.*, s.section_name, c.code, c.title " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_id = c.course_id " +
                     "WHERE e.enrollment_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Enrollment enrollment = extractEnrollmentFromResultSet(rs);
                enrollment.setCourseCode(rs.getString("code"));
                enrollment.setCourseTitle(rs.getString("title"));
                enrollment.setSectionName(rs.getString("section_name"));
                return enrollment;
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching enrollment: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all enrollments for a student
     */
    public static List<Enrollment> getEnrollmentsByStudent(int studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT e.*, s.section_name, s.semester, s.year, c.code, c.title " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_id = c.course_id " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY s.year DESC, s.semester, c.code";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Enrollment enrollment = extractEnrollmentFromResultSet(rs);
                enrollment.setCourseCode(rs.getString("code"));
                enrollment.setCourseTitle(rs.getString("title"));
                enrollment.setSectionName(rs.getString("section_name"));
                enrollments.add(enrollment);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching student enrollments: " + e.getMessage());
        }
        
        return enrollments;
    }
    
    /**
     * Get active (ENROLLED) enrollments for a student
     */
    public static List<Enrollment> getActiveEnrollmentsByStudent(int studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT e.*, s.section_name, s.day_time, s.semester, s.year, c.code, c.title " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_id = c.course_id " +
                     "WHERE e.student_id = ? AND e.status = 'ENROLLED' " +
                     "ORDER BY c.code";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Enrollment enrollment = extractEnrollmentFromResultSet(rs);
                enrollment.setCourseCode(rs.getString("code"));
                enrollment.setCourseTitle(rs.getString("title"));
                enrollment.setSectionName(rs.getString("section_name"));
                enrollments.add(enrollment);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching active enrollments: " + e.getMessage());
        }
        
        return enrollments;
    }
    
    /**
     * Get all enrollments for a section
     */
    public static List<Enrollment> getEnrollmentsBySection(int sectionId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT e.*, st.roll_no, st.first_name, st.last_name " +
                     "FROM enrollments e " +
                     "JOIN students st ON e.student_id = st.student_id " +
                     "WHERE e.section_id = ? AND e.status = 'ENROLLED' " +
                     "ORDER BY st.roll_no";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Enrollment enrollment = extractEnrollmentFromResultSet(rs);
                enrollments.add(enrollment);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching section enrollments: " + e.getMessage());
        }
        
        return enrollments;
    }
    
    /**
     * Get completed courses for a student (for prerequisite checking)
     */
    public static List<Integer> getCompletedCourseIds(int studentId) {
        List<Integer> completedCourseIds = new ArrayList<>();
        String sql = "SELECT DISTINCT s.course_id " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "WHERE e.student_id = ? AND e.status = 'COMPLETED'";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                completedCourseIds.add(rs.getInt("course_id"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching completed courses: " + e.getMessage());
        }
        
        return completedCourseIds;
    }
    
    /**
     * Extract Enrollment object from ResultSet
     */
    private static Enrollment extractEnrollmentFromResultSet(ResultSet rs) throws SQLException {
        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentId(rs.getInt("enrollment_id"));
        enrollment.setStudentId(rs.getInt("student_id"));
        enrollment.setSectionId(rs.getInt("section_id"));
        enrollment.setEnrollmentDate(rs.getDate("enrollment_date").toLocalDate());
        enrollment.setStatus(EnrollmentStatus.fromString(rs.getString("status")));
        
        Date droppedDate = rs.getDate("dropped_date");
        if (droppedDate != null) {
            enrollment.setDroppedDate(droppedDate.toLocalDate());
        }
        
        return enrollment;
    }
}
