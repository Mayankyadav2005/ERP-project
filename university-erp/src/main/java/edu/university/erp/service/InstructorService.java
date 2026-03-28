package edu.university.erp.service;

import edu.university.erp.database.*;
import edu.university.erp.model.*;
import edu.university.erp.util.Constants;

import java.util.*;

/**
 * Service for instructor operations
 * FIXED: Added comprehensive debug logging
 */
public class InstructorService {
    
    /**
     * Get sections taught by instructor (ALL semesters, not just current)
     */
    public static List<Section> getMySections(int instructorId) {
        System.out.println("=== GET MY SECTIONS ===");
        System.out.println("Instructor ID: " + instructorId);
        List<Section> sections = SectionDB.getSectionsByInstructor(instructorId);
        System.out.println("Sections found: " + sections.size());
        System.out.println("=======================\n");
        return sections;
    }
    
    /**
     * Get students enrolled in a section (for gradebook)
     * FIXED: Added debug logging
     */
    public static List<Map<String, Object>> getSectionStudents(int sectionId) {
        System.out.println("=== GET SECTION STUDENTS ===");
        System.out.println("Section ID: " + sectionId);
        
        List<Map<String, Object>> studentList = new ArrayList<>();
        List<Enrollment> enrollments = EnrollmentDB.getEnrollmentsBySection(sectionId);
        
        System.out.println("Enrollments found: " + enrollments.size());
        
        for (Enrollment enrollment : enrollments) {
            System.out.println("\n  Processing enrollment ID: " + enrollment.getEnrollmentId());
            System.out.println("  Student ID: " + enrollment.getStudentId());
            
            Student student = StudentDB.getStudentById(enrollment.getStudentId());
            if (student == null) {
                System.out.println("  WARNING: Student not found!");
                continue;
            }
            
            System.out.println("  Student: " + student.getFullName());
            
            Map<String, Object> studentData = new HashMap<>();
            studentData.put("enrollmentId", enrollment.getEnrollmentId());
            studentData.put("studentId", student.getStudentId());
            studentData.put("rollNo", student.getRollNo());
            studentData.put("name", student.getFullName());
            
            // Get grades - THIS IS WHERE THE BUG MIGHT BE
            Map<String, Double> grades = GradeDB.getGradesMap(enrollment.getEnrollmentId());
            System.out.println("  Grades retrieved: " + grades.size());
            
            studentData.put("quiz", grades.get(Constants.GRADE_QUIZ));
            studentData.put("midterm", grades.get(Constants.GRADE_MIDTERM));
            studentData.put("endsem", grades.get(Constants.GRADE_ENDSEM));
            
            System.out.println("  Quiz: " + grades.get(Constants.GRADE_QUIZ));
            System.out.println("  Midterm: " + grades.get(Constants.GRADE_MIDTERM));
            System.out.println("  End-Sem: " + grades.get(Constants.GRADE_ENDSEM));
            
            // Get final grade
            Map<String, Object> finalGrade = GradeDB.getFinalGrade(enrollment.getEnrollmentId());
            studentData.put("finalScore", finalGrade.get("finalScore"));
            studentData.put("letterGrade", finalGrade.get("letterGrade"));
            
            System.out.println("  Final Score: " + finalGrade.get("finalScore"));
            System.out.println("  Letter Grade: " + finalGrade.get("letterGrade"));
            
            studentList.add(studentData);
        }
        
        System.out.println("\nTotal students processed: " + studentList.size());
        System.out.println("============================\n");
        
        return studentList;
    }
    
    /**
     * Enter or update a grade for a student.
     * FIXED: Added comprehensive validation and debug logging
     * @return null when the grade was saved, otherwise an error message describing why it failed.
     */
    public static String enterGrade(int instructorId, int enrollmentId, String component, double score) {
        System.out.println("\n=== ENTER GRADE ===");
        System.out.println("Instructor ID: " + instructorId);
        System.out.println("Enrollment ID: " + enrollmentId);
        System.out.println("Component: " + component);
        System.out.println("Score: " + score);
        
        // Get enrollment details
        Enrollment enrollment = EnrollmentDB.getEnrollmentById(enrollmentId);
        if (enrollment == null) {
            System.out.println("ERROR: Enrollment not found");
            return "Enrollment not found";
        }
        
        System.out.println("Enrollment found - Section ID: " + enrollment.getSectionId());
        
        // Validate instructor access
        String validation = ValidationService.validateInstructorAccess(instructorId, enrollment.getSectionId());
        if (validation != null) {
            System.out.println("ERROR: Access validation failed - " + validation);
            return validation;
        }
        
        System.out.println("Access validated");
        
        // Validate score
        if (score < 0 || score > 100) {
            System.out.println("ERROR: Invalid score range");
            return "Score must be between 0 and 100";
        }
        
        // Save grade
        Grade grade = new Grade(enrollmentId, component, score);
        System.out.println("Grade object created with component: " + grade.getComponent());
        
        boolean success = GradeDB.saveGrade(grade);
        
        if (success) {
            System.out.println("Grade saved successfully");
            System.out.println("===================\n");
            return null;
        } else {
            System.out.println("ERROR: Failed to save grade");
            System.out.println("===================\n");
            return "Failed to save grade";
        }
    }
    
    /**
     * Compute final grade for a student
     */
    public static String computeFinalGrade(int instructorId, int enrollmentId) {
        // Get enrollment details
        Enrollment enrollment = EnrollmentDB.getEnrollmentById(enrollmentId);
        if (enrollment == null) {
            return "Enrollment not found";
        }
        
        // Validate instructor access
        String validation = ValidationService.validateInstructorAccess(instructorId, enrollment.getSectionId());
        if (validation != null) {
            return validation;
        }
        
        // Get course weights
        Section section = SectionDB.getSectionById(enrollment.getSectionId());
        if (section == null) {
            return "Section not found";
        }
        
        Course course = CourseDB.getCourseById(section.getCourseId());
        if (course == null) {
            return "Course not found";
        }
        
        // Compute and save final grade
        boolean success = GradeDB.computeAndSaveFinalGrade(
            enrollmentId, 
            course.getWeightQuiz(), 
            course.getWeightMidterm(), 
            course.getWeightEndsem()
        );
        
        if (success) {
            return "Final grade computed successfully";
        } else {
            return "Failed to compute final grade";
        }
    }
    
    /**
     * Compute final grades for all students in a section
     */
    public static String computeAllFinalGrades(int instructorId, int sectionId) {
        System.out.println("\n=== COMPUTE ALL FINAL GRADES ===");
        System.out.println("Instructor ID: " + instructorId);
        System.out.println("Section ID: " + sectionId);
        
        // Validate instructor access
        String validation = ValidationService.validateInstructorAccess(instructorId, sectionId);
        if (validation != null) {
            System.out.println("ERROR: " + validation);
            return validation;
        }
        
        // Get course weights
        Section section = SectionDB.getSectionById(sectionId);
        if (section == null) {
            return "Section not found";
        }
        
        Course course = CourseDB.getCourseById(section.getCourseId());
        if (course == null) {
            return "Course not found";
        }
        
        System.out.println("Course: " + course.getCode());
        System.out.println("Weights: Quiz=" + course.getWeightQuiz() + "%, Midterm=" + course.getWeightMidterm() + "%, EndSem=" + course.getWeightEndsem() + "%");
        
        // Get all enrollments
        List<Enrollment> enrollments = EnrollmentDB.getEnrollmentsBySection(sectionId);
        System.out.println("Processing " + enrollments.size() + " enrollments...\n");
        
        int successCount = 0;
        for (Enrollment enrollment : enrollments) {
            System.out.println("Computing for enrollment ID: " + enrollment.getEnrollmentId());
            boolean success = GradeDB.computeAndSaveFinalGrade(
                enrollment.getEnrollmentId(),
                course.getWeightQuiz(),
                course.getWeightMidterm(),
                course.getWeightEndsem()
            );
            if (success) {
                successCount++;
                System.out.println("  ✓ Success");
            } else {
                System.out.println("  ✗ Failed");
            }
        }
        
        String result = "Computed final grades for " + successCount + " out of " + enrollments.size() + " students";
        System.out.println("\n" + result);
        System.out.println("================================\n");
        return result;
    }
    
    /**
     * Get simple statistics for a section
     */
    public static Map<String, Object> getSectionStatistics(int instructorId, int sectionId) {
        Map<String, Object> stats = new HashMap<>();
        
        // Validate instructor access
        if (!ValidationService.instructorTeachesSection(instructorId, sectionId)) {
            stats.put("error", "Access denied");
            return stats;
        }
        
        List<Map<String, Object>> students = getSectionStudents(sectionId);
        stats.put("totalStudents", students.size());
        
        // Calculate averages
        double quizSum = 0, midtermSum = 0, endsemSum = 0, finalSum = 0;
        int quizCount = 0, midtermCount = 0, endsemCount = 0, finalCount = 0;
        
        for (Map<String, Object> student : students) {
            Double quiz = (Double) student.get("quiz");
            Double midterm = (Double) student.get("midterm");
            Double endsem = (Double) student.get("endsem");
            Double finalScore = (Double) student.get("finalScore");
            
            if (quiz != null) { quizSum += quiz; quizCount++; }
            if (midterm != null) { midtermSum += midterm; midtermCount++; }
            if (endsem != null) { endsemSum += endsem; endsemCount++; }
            if (finalScore != null) { finalSum += finalScore; finalCount++; }
        }
        
        stats.put("quizAverage", quizCount > 0 ? String.format("%.2f", quizSum / quizCount) : "N/A");
        stats.put("midtermAverage", midtermCount > 0 ? String.format("%.2f", midtermSum / midtermCount) : "N/A");
        stats.put("endsemAverage", endsemCount > 0 ? String.format("%.2f", endsemSum / endsemCount) : "N/A");
        stats.put("finalAverage", finalCount > 0 ? String.format("%.2f", finalSum / finalCount) : "N/A");
        
        return stats;
    }
    
    /**
     * Prepare data for CSV export
     */
    public static List<Map<String, String>> prepareGradesForExport(int instructorId, int sectionId) {
        // Validate instructor access
        if (!ValidationService.instructorTeachesSection(instructorId, sectionId)) {
            return new ArrayList<>();
        }
        
        List<Map<String, String>> exportData = new ArrayList<>();
        List<Map<String, Object>> students = getSectionStudents(sectionId);
        
        for (Map<String, Object> student : students) {
            Map<String, String> row = new HashMap<>();
            row.put("rollNo", (String) student.get("rollNo"));
            row.put("studentName", (String) student.get("name"));
            row.put("quiz", formatScore(student.get("quiz")));
            row.put("midterm", formatScore(student.get("midterm")));
            row.put("endsem", formatScore(student.get("endsem")));
            row.put("finalScore", formatScore(student.get("finalScore")));
            row.put("letterGrade", (String) student.getOrDefault("letterGrade", ""));
            exportData.add(row);
        }
        
        return exportData;
    }
    
    /**
     * Helper to format score for export
     */
    private static String formatScore(Object score) {
        if (score == null) return "";
        if (score instanceof Double) {
            return String.format("%.2f", (Double) score);
        }
        return score.toString();
    }
}