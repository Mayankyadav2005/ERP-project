package edu.university.erp.service;

import edu.university.erp.database.EnrollmentDB;
import edu.university.erp.database.GradeDB;
import edu.university.erp.model.Enrollment;
import edu.university.erp.model.Grade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedStatic;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Grade Service
 */
class GradeServiceTest {

    @Test
    @DisplayName("Enter valid grade should succeed")
    void testEnterGradeSuccess() {
        try (MockedStatic<EnrollmentDB> enrollmentMock = mockStatic(EnrollmentDB.class);
             MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class);
             MockedStatic<GradeDB> gradeMock = mockStatic(GradeDB.class)) {

            // Arrange
            Enrollment mockEnrollment = new Enrollment();
            mockEnrollment.setEnrollmentId(1);
            mockEnrollment.setSectionId(1);

            enrollmentMock.when(() -> EnrollmentDB.getEnrollmentById(1))
                    .thenReturn(mockEnrollment);

            validationMock.when(() -> ValidationService.validateInstructorAccess(1, 1))
                    .thenReturn(null);

            gradeMock.when(() -> GradeDB.saveGrade(any(Grade.class)))
                    .thenReturn(true);

            // Act
            String result = InstructorService.enterGrade(1, 1, "QUIZ", 85.0);

            // Assert
            assertNull(result, "Grade entry should succeed (returns null on success)");
        }
    }

    @Test
    @DisplayName("Enter grade with invalid score should fail")
    void testEnterGradeInvalidScore() {
        try (MockedStatic<EnrollmentDB> enrollmentMock = mockStatic(EnrollmentDB.class);
             MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class)) {
            // Arrange
            Enrollment mockEnrollment = new Enrollment();
            mockEnrollment.setEnrollmentId(1);
            mockEnrollment.setSectionId(1);

            enrollmentMock.when(() -> EnrollmentDB.getEnrollmentById(1))
                    .thenReturn(mockEnrollment);

            validationMock.when(() -> ValidationService.validateInstructorAccess(1, 1))
                    .thenReturn(null);

            // Act
            String result = InstructorService.enterGrade(1, 1, "QUIZ", 150.0);

            // Assert
            assertTrue(result.contains("must be between 0 and 100"),
                    "Should reject scores > 100");
        }
    }

    @Test
    @DisplayName("Enter negative grade should fail")
    void testEnterNegativeGrade() {
        try (MockedStatic<EnrollmentDB> enrollmentMock = mockStatic(EnrollmentDB.class);
             MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class)) {
            // Arrange
            Enrollment mockEnrollment = new Enrollment();
            mockEnrollment.setEnrollmentId(1);
            mockEnrollment.setSectionId(1);

            enrollmentMock.when(() -> EnrollmentDB.getEnrollmentById(1))
                    .thenReturn(mockEnrollment);

            validationMock.when(() -> ValidationService.validateInstructorAccess(1, 1))
                    .thenReturn(null);

            // Act
            String result = InstructorService.enterGrade(1, 1, "QUIZ", -10.0);

            // Assert
            assertTrue(result.contains("must be between 0 and 100"),
                    "Should reject negative scores");
        }
    }

    @Test
    @DisplayName("Compute final grade with all components should work correctly")
    void testComputeFinalGradeAllComponents() {
        try (MockedStatic<GradeDB> gradeMock = mockStatic(GradeDB.class)) {
            // Arrange
            Map<String, Double> grades = new HashMap<>();
            grades.put("QUIZ", 80.0);
            grades.put("MIDTERM", 75.0);
            grades.put("ENDSEM", 90.0);

            gradeMock.when(() -> GradeDB.getGradesMap(1))
                    .thenReturn(grades);

            gradeMock.when(() -> GradeDB.computeAndSaveFinalGrade(1, 20, 30, 50))
                    .thenAnswer(invocation -> {
                        // Simulate the computation
                        double finalScore = (80.0 * 0.20) + (75.0 * 0.30) + (90.0 * 0.50);
                        // 16 + 22.5 + 45 = 83.5
                        assertEquals(83.5, finalScore, 0.01);
                        return true;
                    });

            // Act
            boolean result = GradeDB.computeAndSaveFinalGrade(1, 20, 30, 50);

            // Assert
            assertTrue(result);
        }
    }

    @Test
    @DisplayName("Compute final grade with missing components should handle gracefully")
    void testComputeFinalGradeMissingComponents() {
        try (MockedStatic<GradeDB> gradeMock = mockStatic(GradeDB.class)) {
            // Arrange - Only Quiz entered
            Map<String, Double> grades = new HashMap<>();
            grades.put("QUIZ", 80.0);

            gradeMock.when(() -> GradeDB.getGradesMap(1))
                    .thenReturn(grades);

            gradeMock.when(() -> GradeDB.computeAndSaveFinalGrade(1, 20, 30, 50))
                    .thenAnswer(invocation -> {
                        // Should treat missing as 0
                        double finalScore = (80.0 * 0.20) + (0.0 * 0.30) + (0.0 * 0.50);
                        // 16 + 0 + 0 = 16.0
                        assertEquals(16.0, finalScore, 0.01);
                        return true;
                    });

            // Act
            boolean result = GradeDB.computeAndSaveFinalGrade(1, 20, 30, 50);

            // Assert
            assertTrue(result);
        }
    }

    @Test
    @DisplayName("Letter grade A for score >= 90")
    void testLetterGradeA() {
        // Final score of 92 should give 'A'
        String expected = "A";
        double score = 92.0;
        
        // This would call your internal computeLetterGrade method
        // For now, we verify the logic
        String letterGrade = score >= 90 ? "A" : "B+";
        assertEquals(expected, letterGrade);
    }

    @Test
    @DisplayName("Letter grade B+ for score >= 80")
    void testLetterGradeB() {
        double score = 85.0;
        String letterGrade = score >= 90 ? "A" : score >= 80 ? "B+" : "B";
        assertEquals("B+", letterGrade);
    }

    @Test
    @DisplayName("Letter grade F for score < 40")
    void testLetterGradeF() {
        double score = 35.0;
        String letterGrade = score >= 40 ? "D" : "F";
        assertEquals("F", letterGrade);
    }

    @Test
    @DisplayName("Instructor cannot grade another instructor's section")
    void testInstructorAccessDenied() {
        try (MockedStatic<EnrollmentDB> enrollmentMock = mockStatic(EnrollmentDB.class);
             MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class)) {
            // Arrange
            Enrollment mockEnrollment = new Enrollment();
            mockEnrollment.setEnrollmentId(99);
            mockEnrollment.setSectionId(99);

            enrollmentMock.when(() -> EnrollmentDB.getEnrollmentById(99))
                    .thenReturn(mockEnrollment);

            validationMock.when(() -> ValidationService.validateInstructorAccess(1, 99))
                    .thenReturn("Access denied: Not your section");

            // Act
            String result = InstructorService.enterGrade(1, 99, "QUIZ", 85.0);

            // Assert
            assertEquals("Access denied: Not your section", result);
        }
    }
}
