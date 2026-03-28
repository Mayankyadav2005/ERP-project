package edu.university.erp.database;

import edu.university.erp.model.Section;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for Section operations in ERP DB
 * Handles sections and section-instructor assignments (multiple instructors per section)
 */
public class SectionDB {
    
    /**
     * Create a new section
     */
    public static boolean createSection(Section section) {
        String sql = "INSERT INTO sections (course_id, section_name, semester, year, day_time, room, capacity, enrolled_count) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, section.getCourseId());
            stmt.setString(2, section.getSectionName());
            stmt.setString(3, section.getSemester());
            stmt.setInt(4, section.getYear());
            stmt.setString(5, section.getDayTime());
            stmt.setString(6, section.getRoom());
            stmt.setInt(7, section.getCapacity());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    section.setSectionId(rs.getInt(1));
                    return true;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating section: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Assign instructor to a section (supports multiple instructors)
     */
    public static boolean assignInstructor(int sectionId, int instructorId) {
        String sql = "INSERT INTO section_instructors (section_id, instructor_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            stmt.setInt(2, instructorId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error assigning instructor: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove instructor from a section
     */
    public static boolean removeInstructor(int sectionId, int instructorId) {
        String sql = "DELETE FROM section_instructors WHERE section_id = ? AND instructor_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            stmt.setInt(2, instructorId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error removing instructor: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get all sections with course and instructor details
     */
    public static List<Section> getAllSections() {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT s.*, c.code, c.title " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_id = c.course_id " +
                     "ORDER BY s.year DESC, s.semester, c.code, s.section_name";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Section section = extractSectionFromResultSet(rs);
                section.setCourseCode(rs.getString("code"));
                section.setCourseTitle(rs.getString("title"));
                section.setInstructorNames(getInstructorNamesForSection(section.getSectionId()));
                sections.add(section);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching sections: " + e.getMessage());
        }
        
        return sections;
    }
    
    /**
     * Get sections for current semester/year
     */
    public static List<Section> getCurrentSections(String semester, int year) {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT s.*, c.code, c.title " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_id = c.course_id " +
                     "WHERE s.semester = ? AND s.year = ? " +
                     "ORDER BY c.code, s.section_name";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, semester);
            stmt.setInt(2, year);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Section section = extractSectionFromResultSet(rs);
                section.setCourseCode(rs.getString("code"));
                section.setCourseTitle(rs.getString("title"));
                section.setInstructorNames(getInstructorNamesForSection(section.getSectionId()));
                sections.add(section);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching current sections: " + e.getMessage());
        }
        
        return sections;
    }
    
    /**
     * Get sections taught by a specific instructor
     */
    public static List<Section> getSectionsByInstructor(int instructorId) {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT s.*, c.code, c.title " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_id = c.course_id " +
                     "JOIN section_instructors si ON s.section_id = si.section_id " +
                     "WHERE si.instructor_id = ? " +
                     "ORDER BY s.year DESC, s.semester, c.code, s.section_name";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Section section = extractSectionFromResultSet(rs);
                section.setCourseCode(rs.getString("code"));
                section.setCourseTitle(rs.getString("title"));
                section.setInstructorNames(getInstructorNamesForSection(section.getSectionId()));
                sections.add(section);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching instructor sections: " + e.getMessage());
        }
        
        return sections;
    }
    
    /**
     * Check if instructor teaches a specific section
     */
    public static boolean isInstructorAssignedToSection(int instructorId, int sectionId) {
        String sql = "SELECT COUNT(*) FROM section_instructors WHERE instructor_id = ? AND section_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructorId);
            stmt.setInt(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking instructor assignment: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get section by ID with full details
     */
    public static Section getSectionById(int sectionId) {
        String sql = "SELECT s.*, c.code, c.title " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_id = c.course_id " +
                     "WHERE s.section_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Section section = extractSectionFromResultSet(rs);
                section.setCourseCode(rs.getString("code"));
                section.setCourseTitle(rs.getString("title"));
                section.setInstructorNames(getInstructorNamesForSection(sectionId));
                return section;
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching section: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Update enrolled count for a section
     */
    public static boolean updateEnrolledCount(int sectionId, int newCount) {
        String sql = "UPDATE sections SET enrolled_count = ? WHERE section_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newCount);
            stmt.setInt(2, sectionId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating enrolled count: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Increment enrolled count (used during registration)
     */
    public static boolean incrementEnrolledCount(int sectionId) {
        String sql = "UPDATE sections SET enrolled_count = enrolled_count + 1 WHERE section_id = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error incrementing enrolled count: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Decrement enrolled count (used during drop)
     */
    public static boolean decrementEnrolledCount(int sectionId) {
        String sql = "UPDATE sections SET enrolled_count = enrolled_count - 1 WHERE section_id = ? AND enrolled_count > 0";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error decrementing enrolled count: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get instructor names for a section (comma-separated if multiple)
     */
    private static String getInstructorNamesForSection(int sectionId) {
        StringBuilder names = new StringBuilder();
        String sql = "SELECT i.first_name, i.last_name " +
                     "FROM instructors i " +
                     "JOIN section_instructors si ON i.instructor_id = si.instructor_id " +
                     "WHERE si.section_id = ? " +
                     "ORDER BY i.last_name, i.first_name";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(rs.getString("first_name")).append(" ").append(rs.getString("last_name"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching instructor names: " + e.getMessage());
        }
        
        return names.length() > 0 ? names.toString() : "TBA";
    }
    
    /**
     * Extract Section object from ResultSet
     */
    private static Section extractSectionFromResultSet(ResultSet rs) throws SQLException {
        Section section = new Section();
        section.setSectionId(rs.getInt("section_id"));
        section.setCourseId(rs.getInt("course_id"));
        section.setSectionName(rs.getString("section_name"));
        section.setSemester(rs.getString("semester"));
        section.setYear(rs.getInt("year"));
        section.setDayTime(rs.getString("day_time"));
        section.setRoom(rs.getString("room"));
        section.setCapacity(rs.getInt("capacity"));
        section.setEnrolledCount(rs.getInt("enrolled_count"));
        return section;
    }
}
