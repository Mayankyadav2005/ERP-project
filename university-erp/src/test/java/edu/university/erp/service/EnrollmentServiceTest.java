package edu.university.erp.service;

import edu.university.erp.database.EnrollmentDB;
import edu.university.erp.database.SectionDB;
import edu.university.erp.database.SettingsDB;
import edu.university.erp.model.Enrollment;
import edu.university.erp.model.EnrollmentStatus;
import edu.university.erp.model.Section;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedStatic;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Enrollment Service
 */
class EnrollmentServiceTest {

    @BeforeEach
    void setUp() {
        // Reset any state if needed
    }

    @Test
    @DisplayName("Register for section with available seats should succeed")
    void testRegisterForSectionSuccess() {
        try (MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class);
             MockedStatic<EnrollmentDB> enrollmentMock = mockStatic(EnrollmentDB.class);
             MockedStatic<SettingsDB> settingsMock = mockStatic(SettingsDB.class)) {

            // Arrange
            validationMock.when(() -> ValidationService.validateRegistration(1, 1))
                    .thenReturn(null); // No validation errors

            settingsMock.when(SettingsDB::isMaintenanceModeOn)
                    .thenReturn(false);

            enrollmentMock.when(() -> EnrollmentDB.createEnrollment(any(Enrollment.class)))
                    .thenReturn(true);

            // Act
            String result = StudentService.registerForSection(1, 1);

            // Assert
            assertTrue(result.contains("success") || result.contains("Success"),
                    "Registration should succeed");
        }
    }

    @Test
    @DisplayName("Register for full section should fail")
    void testRegisterForFullSection() {
        try (MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class)) {
            // Arrange
            validationMock.when(() -> ValidationService.validateRegistration(1, 1))
                    .thenReturn("Section is full");

            // Act
            String result = StudentService.registerForSection(1, 1);

            // Assert
            assertEquals("Section is full", result);
        }
    }

    @Test
    @DisplayName("Register for duplicate section should fail")
    void testRegisterForDuplicateSection() {
        try (MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class)) {
            // Arrange
            validationMock.when(() -> ValidationService.validateRegistration(1, 1))
                    .thenReturn("Already registered for this section");

            // Act
            String result = StudentService.registerForSection(1, 1);

            // Assert
            assertEquals("Already registered for this section", result);
        }
    }

    @Test
    @DisplayName("Register during maintenance mode should fail")
    void testRegisterDuringMaintenance() {
        try (MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class)) {
            // Arrange
            validationMock.when(() -> ValidationService.validateRegistration(anyInt(), anyInt()))
                    .thenReturn("System is in maintenance mode");

            // Act
            String result = StudentService.registerForSection(1, 1);

            // Assert
            assertTrue(result.contains("maintenance"),
                    "Should block registration during maintenance");
        }
    }

    @Test
    @DisplayName("Drop section before deadline should succeed")
    void testDropSectionSuccess() {
        try (MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class);
             MockedStatic<EnrollmentDB> enrollmentMock = mockStatic(EnrollmentDB.class)) {

            // Arrange
            validationMock.when(ValidationService::validateDrop)
                    .thenReturn(null); // No errors

            enrollmentMock.when(() -> EnrollmentDB.dropEnrollment(1))
                    .thenReturn(true);

            // Act
            String result = StudentService.dropSection(1);

            // Assert
            assertTrue(result.contains("success") || result.contains("Success"),
                    "Drop should succeed before deadline");
        }
    }

    @Test
    @DisplayName("Drop section after deadline should fail")
    void testDropSectionAfterDeadline() {
        try (MockedStatic<ValidationService> validationMock = mockStatic(ValidationService.class)) {
            // Arrange
            validationMock.when(ValidationService::validateDrop)
                    .thenReturn("Drop deadline has passed");

            // Act
            String result = StudentService.dropSection(1);

            // Assert
            assertEquals("Drop deadline has passed", result);
        }
    }

    @Test
    @DisplayName("Get student registrations should return correct list")
    void testGetStudentRegistrations() {
        try (MockedStatic<EnrollmentDB> enrollmentMock = mockStatic(EnrollmentDB.class)) {
            // Arrange
            List<Enrollment> mockEnrollments = new ArrayList<>();
            Enrollment e1 = new Enrollment(1, 1, LocalDate.now());
            e1.setEnrollmentId(1);
            e1.setStatus(EnrollmentStatus.ENROLLED);
            mockEnrollments.add(e1);

            enrollmentMock.when(() -> EnrollmentDB.getActiveEnrollmentsByStudent(1))
                    .thenReturn(mockEnrollments);

            // Act
            List<Enrollment> result = StudentService.getMyRegistrations(1);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(EnrollmentStatus.ENROLLED, result.get(0).getStatus());
        }
    }
}
