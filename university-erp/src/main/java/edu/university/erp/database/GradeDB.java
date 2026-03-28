package edu.university.erp.database;

import edu.university.erp.model.Grade;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Data access object for Grade operations
 * FIXED: Proper grade retrieval and persistence with enhanced debugging
 * CRITICAL FIX: Proper NULL handling for final grades
 */
public class GradeDB {
    
    /**
     * Save or update a grade component (Quiz, Midterm, End-Sem)
     * FIXED: Ensures component normalization before saving
     */
    public static boolean saveGrade(Grade grade) {
        System.out.println("=== SAVING GRADE ===");
        System.out.println("Enrollment ID: " + grade.getEnrollmentId());
        System.out.println("Component (before normalization): " + grade.getComponent());
        
        // CRITICAL FIX: Normalize component name before saving
        String normalizedComponent = normalizeComponent(grade.getComponent());
        System.out.println("Component (after normalization): " + normalizedComponent);
        System.out.println("Score: " + grade.getScore());
        
        // Try UPDATE first
        String updateSql = "UPDATE grades SET score = ?, max_score = ? " +
                          "WHERE enrollment_id = ? AND UPPER(TRIM(component)) = ?";
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
            
            updateStmt.setDouble(1, grade.getScore());
            updateStmt.setDouble(2, grade.getMaxScore());
            updateStmt.setInt(3, grade.getEnrollmentId());
            updateStmt.setString(4, normalizedComponent);
            
            int rowsUpdated = updateStmt.executeUpdate();
            
            if (rowsUpdated > 0) {
                System.out.println("Grade UPDATED successfully");
                return true;
            }
            
            // If no rows updated, INSERT new grade
            System.out.println("No existing grade found, inserting new...");
            String insertSql = "INSERT INTO grades (enrollment_id, component, score, max_score) " +
                              "VALUES (?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, grade.getEnrollmentId());
                insertStmt.setString(2, normalizedComponent);
                insertStmt.setDouble(3, grade.getScore());
                insertStmt.setDouble(4, grade.getMaxScore());
                
                int rowsInserted = insertStmt.executeUpdate();
                if (rowsInserted > 0) {
                    System.out.println("Grade INSERTED successfully");
                    
                    // VERIFY: Read back what was just inserted
                    String verifySql = "SELECT component, score FROM grades WHERE enrollment_id = ? AND UPPER(TRIM(component)) = ?";
                    try (PreparedStatement verifyStmt = conn.prepareStatement(verifySql)) {
                        verifyStmt.setInt(1, grade.getEnrollmentId());
                        verifyStmt.setString(2, normalizedComponent);
                        ResultSet rs = verifyStmt.executeQuery();
                        if (rs.next()) {
                            System.out.println("VERIFICATION: Grade found in DB - Component: " + rs.getString("component") + ", Score: " + rs.getDouble("score"));
                        } else {
                            System.out.println("WARNING: Grade not found after insert!");
                        }
                    }
                    
                    return true;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("ERROR saving grade: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("Grade save FAILED");
        return false;
    }
    
    /**
     * Get all grade components for an enrollment as a map
     * FIXED: Normalize component names when retrieving
     */
    public static Map<String, Double> getGradesMap(int enrollmentId) {
        Map<String, Double> grades = new HashMap<>();
        String sql = "SELECT UPPER(TRIM(component)) as component, score FROM grades WHERE enrollment_id = ?";
        
        System.out.println("=== FETCHING GRADES ===");
        System.out.println("Enrollment ID: " + enrollmentId);
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                String component = rs.getString("component");
                double score = rs.getDouble("score");
                grades.put(component, score);
                count++;
                System.out.println("  Found: " + component + " = " + score);
            }
            
            if (count == 0) {
                System.out.println("  WARNING: No grades found!");
                
                // DIAGNOSTIC: Check if any grades exist for this enrollment_id
                String diagnosticSql = "SELECT component, score FROM grades WHERE enrollment_id = ?";
                try (PreparedStatement diagStmt = conn.prepareStatement(diagnosticSql)) {
                    diagStmt.setInt(1, enrollmentId);
                    ResultSet diagRs = diagStmt.executeQuery();
                    System.out.println("  DIAGNOSTIC - Raw grades in DB:");
                    while (diagRs.next()) {
                        System.out.println("    Component (raw): '" + diagRs.getString("component") + "' = " + diagRs.getDouble("score"));
                    }
                }
            } else {
                System.out.println("  Total grades fetched: " + count);
            }
            
        } catch (SQLException e) {
            System.err.println("ERROR fetching grades: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("===================\n");
        return grades;
    }
    
    /**
     * Get final grade for an enrollment
     * CRITICAL FIX: Proper NULL handling for final_score
     */
    public static Map<String, Object> getFinalGrade(int enrollmentId) {
        Map<String, Object> result = new HashMap<>();
        String sql = "SELECT final_score, letter_grade FROM final_grades WHERE enrollment_id = ?";
        
        System.out.println("=== FETCHING FINAL GRADE ===");
        System.out.println("Enrollment ID: " + enrollmentId);
        
        try (Connection conn = DatabaseManager.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // CRITICAL FIX: Check for NULL before getting double value
                double finalScore = rs.getDouble("final_score");
                if (rs.wasNull()) {
                    System.out.println("  Final Score: NULL");
                    result.put("finalScore", null);
                } else {
                    System.out.println("  Final Score: " + finalScore);
                    result.put("finalScore", finalScore);
                }
                
                String letterGrade = rs.getString("letter_grade");
                System.out.println("  Letter Grade: " + letterGrade);
                result.put("letterGrade", letterGrade);
            } else {
                System.out.println("  No final grade record found");
                result.put("finalScore", null);
                result.put("letterGrade", null);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching final grade: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("============================\n");
        return result;
    }
    
    /**
     * Compute and save final grade for a student
     * FIXED: Enhanced debugging and proper calculation with normalized component names
     */
    public static boolean computeAndSaveFinalGrade(int enrollmentId, int weightQuiz, 
                                                   int weightMidterm, int weightEndsem) {
        try (Connection conn = DatabaseManager.getERPConnection()) {
            
            // Step 1: Get all component scores
            Map<String, Double> grades = getGradesMap(enrollmentId);
            
            System.out.println("=== FINAL GRADE COMPUTATION ===");
            System.out.println("Enrollment ID: " + enrollmentId);
            System.out.println("Weights - Quiz: " + weightQuiz + "%, Midterm: " + weightMidterm + "%, End-Sem: " + weightEndsem + "%");
            
            // Step 2: Get individual scores with normalized keys (default to 0 if not entered)
            Double quizScore = grades.get("QUIZ");
            Double midtermScore = grades.get("MIDTERM");
            Double endsemScore = grades.get("ENDSEM");
            
            System.out.println("Retrieved grades from map:");
            System.out.println("  Quiz Score: " + (quizScore != null ? quizScore : "NOT FOUND (using 0)"));
            System.out.println("  Midterm Score: " + (midtermScore != null ? midtermScore : "NOT FOUND (using 0)"));
            System.out.println("  End-Sem Score: " + (endsemScore != null ? endsemScore : "NOT FOUND (using 0)"));
            
            // Use 0.0 if null
            double quiz = quizScore != null ? quizScore : 0.0;
            double midterm = midtermScore != null ? midtermScore : 0.0;
            double endsem = endsemScore != null ? endsemScore : 0.0;
            
            // Step 3: Calculate weighted final score
            double finalScore = (quiz * weightQuiz / 100.0) + 
                               (midterm * weightMidterm / 100.0) + 
                               (endsem * weightEndsem / 100.0);
            
            System.out.println("Calculation: (" + quiz + " × " + weightQuiz + "/100) + (" + 
                             midterm + " × " + weightMidterm + "/100) + (" + 
                             endsem + " × " + weightEndsem + "/100)");
            System.out.println("Final Score: " + finalScore);
            
            // Step 4: Determine letter grade
            String letterGrade = computeLetterGrade(finalScore);
            System.out.println("Letter Grade: " + letterGrade);
            
            // Step 5: Save to final_grades table
            String sql = "INSERT INTO final_grades (enrollment_id, final_score, letter_grade) " +
                        "VALUES (?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE final_score = ?, letter_grade = ?, computed_at = CURRENT_TIMESTAMP";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, enrollmentId);
                stmt.setDouble(2, finalScore);
                stmt.setString(3, letterGrade);
                stmt.setDouble(4, finalScore);
                stmt.setString(5, letterGrade);
                
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    System.out.println("Final grade saved to database successfully");
                    
                    // VERIFICATION: Read back what was just saved
                    String verifySql = "SELECT final_score, letter_grade FROM final_grades WHERE enrollment_id = ?";
                    try (PreparedStatement verifyStmt = conn.prepareStatement(verifySql)) {
                        verifyStmt.setInt(1, enrollmentId);
                        ResultSet rs = verifyStmt.executeQuery();
                        if (rs.next()) {
                            double verifyScore = rs.getDouble("final_score");
                            String verifyGrade = rs.getString("letter_grade");
                            System.out.println("VERIFICATION: Final grade in DB - Score: " + verifyScore + ", Grade: " + verifyGrade);
                        } else {
                            System.out.println("WARNING: Final grade not found after save!");
                        }
                    }
                    
                    System.out.println("================================\n");
                    return true;
                } else {
                    System.out.println("WARNING: No rows affected during save");
                    System.out.println("================================\n");
                    return false;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("ERROR computing final grade: " + e.getMessage());
            e.printStackTrace();
            System.out.println("================================\n");
        }
        
        return false;
    }
    
    /**
     * Compute letter grade from numeric score
     */
    private static String computeLetterGrade(double score) {
        if (score >= 90) return "A";
        else if (score >= 80) return "B+";
        else if (score >= 70) return "B";
        else if (score >= 60) return "C+";
        else if (score >= 50) return "C";
        else if (score >= 40) return "D";
        else return "F";
    }
    
    /**
     * Normalize component name (CRITICAL FIX)
     * Ensures consistent formatting: uppercase and trimmed
     */
    private static String normalizeComponent(String component) {
        if (component == null) {
            return null;
        }
        return component.trim().toUpperCase();
    }
    
    /**
     * Delete all grades for an enrollment (used when dropping)
     */
    public static boolean deleteGradesForEnrollment(int enrollmentId) {
        try (Connection conn = DatabaseManager.getERPConnection()) {
            
            // Delete from final_grades
            String sql1 = "DELETE FROM final_grades WHERE enrollment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql1)) {
                stmt.setInt(1, enrollmentId);
                stmt.executeUpdate();
            }
            
            // Delete from grades
            String sql2 = "DELETE FROM grades WHERE enrollment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql2)) {
                stmt.setInt(1, enrollmentId);
                return stmt.executeUpdate() >= 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting grades: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
}