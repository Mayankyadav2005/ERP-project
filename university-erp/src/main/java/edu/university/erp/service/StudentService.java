package edu.university.erp.service;

import edu.university.erp.database.*;
import edu.university.erp.model.*;
import edu.university.erp.util.Constants;

import java.time.LocalDate;
import java.util.*;

/**
 * Service for student operations
 * FIXED: Show ALL sections in catalog, not just current semester
 */
public class StudentService {
    
    /**
     * Get course catalog (ALL sections available)
     * FIX #1: Removed semester/year filter to show all sections
     */
    public static List<Section> getCourseCatalog() {
        return SectionDB.getAllSections();
    }
    
    /**
     * Register for a section
     */
    public static String registerForSection(int studentId, int sectionId) {
        // Validate registration
        String validation = ValidationService.validateRegistration(studentId, sectionId);
        if (validation != null) {
            return validation;
        }
        
        // Create enrollment
        Enrollment enrollment = new Enrollment(studentId, sectionId, LocalDate.now());
        boolean success = EnrollmentDB.createEnrollment(enrollment);
        
        if (success) {
            return Constants.MSG_REGISTRATION_SUCCESS;
        } else {
            return Constants.MSG_REGISTRATION_FAILED;
        }
    }
    
    /**
     * Drop a section
     */
    public static String dropSection(int enrollmentId) {
        // Validate drop
        String validation = ValidationService.validateDrop();
        if (validation != null) {
            return validation;
        }
        
        // Drop enrollment
        boolean success = EnrollmentDB.dropEnrollment(enrollmentId);
        
        if (success) {
            return Constants.MSG_DROP_SUCCESS;
        } else {
            return Constants.MSG_DROP_FAILED;
        }
    }
    
    /**
     * Get student's current registrations
     */
    public static List<Enrollment> getMyRegistrations(int studentId) {
        return EnrollmentDB.getActiveEnrollmentsByStudent(studentId);
    }
    
    /**
     * Get student's timetable (active enrollments with day/time)
     */
    public static List<Map<String, String>> getMyTimetable(int studentId) {
        List<Map<String, String>> timetable = new ArrayList<>();
        List<Enrollment> enrollments = EnrollmentDB.getActiveEnrollmentsByStudent(studentId);
        
        for (Enrollment enrollment : enrollments) {
            Section section = SectionDB.getSectionById(enrollment.getSectionId());
            if (section != null) {
                Map<String, String> entry = new HashMap<>();
                entry.put("courseCode", section.getCourseCode());
                entry.put("courseTitle", section.getCourseTitle());
                entry.put("sectionName", section.getSectionName());
                entry.put("dayTime", section.getDayTime());
                entry.put("room", section.getRoom());
                entry.put("instructor", section.getInstructorNames());
                timetable.add(entry);
            }
        }
        
        return timetable;
    }
    
    /**
     * Get student's grades for all enrollments
     */
    public static List<Map<String, Object>> getMyGrades(int studentId) {
        List<Map<String, Object>> gradesList = new ArrayList<>();
        List<Enrollment> enrollments = EnrollmentDB.getEnrollmentsByStudent(studentId);
        
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) {
                continue; // Skip dropped enrollments
            }
            
            Section section = SectionDB.getSectionById(enrollment.getSectionId());
            if (section == null) continue;
            
            Course course = CourseDB.getCourseById(section.getCourseId());
            if (course == null) continue;
            
            Map<String, Object> gradeEntry = new HashMap<>();
            gradeEntry.put("courseCode", course.getCode());
            gradeEntry.put("courseTitle", course.getTitle());
            gradeEntry.put("sectionName", section.getSectionName());
            
            // Get component grades
            Map<String, Double> grades = GradeDB.getGradesMap(enrollment.getEnrollmentId());
            gradeEntry.put("quiz", grades.getOrDefault(Constants.GRADE_QUIZ, null));
            gradeEntry.put("midterm", grades.getOrDefault(Constants.GRADE_MIDTERM, null));
            gradeEntry.put("endsem", grades.getOrDefault(Constants.GRADE_ENDSEM, null));
            
            // Get final grade
            Map<String, Object> finalGrade = GradeDB.getFinalGrade(enrollment.getEnrollmentId());
            gradeEntry.put("finalScore", finalGrade.get("finalScore"));
            gradeEntry.put("letterGrade", finalGrade.get("letterGrade"));
            
            gradesList.add(gradeEntry);
        }
        
        return gradesList;
    }
    
    /**
     * Generate transcript data for export
     */
    public static List<Map<String, String>> generateTranscript(int studentId) {
        List<Map<String, String>> transcript = new ArrayList<>();
        List<Enrollment> enrollments = EnrollmentDB.getEnrollmentsByStudent(studentId);
        
        for (Enrollment enrollment : enrollments) {
            // Include only completed or enrolled courses
            if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
                continue;
            }
            
            Section section = SectionDB.getSectionById(enrollment.getSectionId());
            if (section == null) continue;
            
            Course course = CourseDB.getCourseById(section.getCourseId());
            if (course == null) continue;
            
            Map<String, String> entry = new HashMap<>();
            entry.put("courseCode", course.getCode());
            entry.put("courseTitle", course.getTitle());
            entry.put("credits", String.valueOf(course.getCredits()));
            entry.put("semester", section.getSemester());
            entry.put("year", String.valueOf(section.getYear()));
            
            // Get final grade
            Map<String, Object> finalGrade = GradeDB.getFinalGrade(enrollment.getEnrollmentId());
            String letterGrade = (String) finalGrade.get("letterGrade");
            entry.put("grade", letterGrade != null ? letterGrade : "In Progress");
            
            transcript.add(entry);
        }
        
        return transcript;
    }
}
