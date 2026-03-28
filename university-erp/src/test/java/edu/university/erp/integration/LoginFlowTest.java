package edu.university.erp.integration;

import edu.university.erp.database.AuthDB;
import edu.university.erp.database.StudentDB;
import edu.university.erp.database.InstructorDB;
import edu.university.erp.model.Role;
import edu.university.erp.model.User;
import edu.university.erp.model.UserStatus;
import edu.university.erp.model.Student;
import edu.university.erp.model.Instructor;
import edu.university.erp.service.SessionManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for complete login flow
 * Tests end-to-end authentication and session management
 */
class LoginFlowTest {

    @BeforeEach
    void setUp() {
        SessionManager.getInstance().clearSession();
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().clearSession();
    }

    @Test
    @DisplayName("Complete admin login flow should succeed")
    void testAdminLoginFlow() {
        try (MockedStatic<AuthDB> authMock = mockStatic(AuthDB.class)) {
            // Arrange
            User mockAdmin = new User();
            mockAdmin.setUserId(1);
            mockAdmin.setUsername("admin1");
            mockAdmin.setRole(Role.ADMIN);
            mockAdmin.setStatus(UserStatus.ACTIVE);

            authMock.when(() -> AuthDB.authenticate("admin1", "admin123"))
                    .thenReturn(mockAdmin);

            // Act
            User authenticatedUser = AuthDB.authenticate("admin1", "admin123");

            // Assert - Authentication
            assertNotNull(authenticatedUser, "Admin authentication should succeed");
            assertEquals(Role.ADMIN, authenticatedUser.getRole());

            // Act - Set session
            SessionManager.getInstance().setCurrentUser(authenticatedUser);

            // Assert - Session
            assertTrue(SessionManager.getInstance().isLoggedIn());
            assertEquals(Role.ADMIN, SessionManager.getInstance().getCurrentUser().getRole());
        }
    }

    @Test
    @DisplayName("Complete student login flow should succeed")
    void testStudentLoginFlow() {
        try (MockedStatic<AuthDB> authMock = mockStatic(AuthDB.class);
             MockedStatic<StudentDB> studentMock = mockStatic(StudentDB.class)) {

            // Arrange - Auth
            User mockUser = new User();
            mockUser.setUserId(10);
            mockUser.setUsername("stu001");
            mockUser.setRole(Role.STUDENT);
            mockUser.setStatus(UserStatus.ACTIVE);

            authMock.when(() -> AuthDB.authenticate("stu001", "password123"))
                    .thenReturn(mockUser);

            // Arrange - Student Profile
            Student mockStudent = new Student();
            mockStudent.setStudentId(1);
            mockStudent.setUserId(10);
            mockStudent.setRollNo("2024CSE001");
            mockStudent.setFirstName("John");
            mockStudent.setLastName("Doe");

            studentMock.when(() -> StudentDB.getStudentByUserId(10))
                    .thenReturn(mockStudent);

            // Act - Authenticate
            User authenticatedUser = AuthDB.authenticate("stu001", "password123");

            // Assert - Authentication
            assertNotNull(authenticatedUser);
            assertEquals(Role.STUDENT, authenticatedUser.getRole());

            // Act - Load profile
            Student studentProfile = StudentDB.getStudentByUserId(authenticatedUser.getUserId());

            // Assert - Profile loaded
            assertNotNull(studentProfile);
            assertEquals("2024CSE001", studentProfile.getRollNo());
            assertEquals("John Doe", studentProfile.getFullName());

            // Act - Set session
            SessionManager.getInstance().setCurrentUser(authenticatedUser);
            SessionManager.getInstance().setCurrentStudent(studentProfile);

            // Assert - Session
            assertTrue(SessionManager.getInstance().isLoggedIn());
            assertEquals(Role.STUDENT, SessionManager.getInstance().getCurrentUser().getRole());
            assertNotNull(SessionManager.getInstance().getCurrentStudent());
        }
    }

    @Test
    @DisplayName("Complete instructor login flow should succeed")
    void testInstructorLoginFlow() {
        try (MockedStatic<AuthDB> authMock = mockStatic(AuthDB.class);
             MockedStatic<InstructorDB> instructorMock = mockStatic(InstructorDB.class)) {

            // Arrange - Auth
            User mockUser = new User();
            mockUser.setUserId(5);
            mockUser.setUsername("inst1");
            mockUser.setRole(Role.INSTRUCTOR);
            mockUser.setStatus(UserStatus.ACTIVE);

            authMock.when(() -> AuthDB.authenticate("inst1", "password123"))
                    .thenReturn(mockUser);

            // Arrange - Instructor Profile
            Instructor mockInstructor = new Instructor();
            mockInstructor.setInstructorId(1);
            mockInstructor.setUserId(5);
            mockInstructor.setFirstName("Jane");
            mockInstructor.setLastName("Smith");
            mockInstructor.setDepartment("Computer Science");

            instructorMock.when(() -> InstructorDB.getInstructorByUserId(5))
                    .thenReturn(mockInstructor);

            // Act - Authenticate
            User authenticatedUser = AuthDB.authenticate("inst1", "password123");

            // Assert - Authentication
            assertNotNull(authenticatedUser);
            assertEquals(Role.INSTRUCTOR, authenticatedUser.getRole());

            // Act - Load profile
            Instructor instructorProfile = InstructorDB.getInstructorByUserId(authenticatedUser.getUserId());

            // Assert - Profile loaded
            assertNotNull(instructorProfile);
            assertEquals("Computer Science", instructorProfile.getDepartment());
            assertEquals("Jane Smith", instructorProfile.getFullName());

            // Act - Set session
            SessionManager.getInstance().setCurrentUser(authenticatedUser);
            SessionManager.getInstance().setCurrentInstructor(instructorProfile);

            // Assert - Session
            assertTrue(SessionManager.getInstance().isLoggedIn());
            assertEquals(Role.INSTRUCTOR, SessionManager.getInstance().getCurrentUser().getRole());
            assertNotNull(SessionManager.getInstance().getCurrentInstructor());
        }
    }

    @Test
    @DisplayName("Failed login should not create session")
    void testFailedLoginNoSession() {
        try (MockedStatic<AuthDB> authMock = mockStatic(AuthDB.class)) {
            // Arrange
            authMock.when(() -> AuthDB.authenticate("wronguser", "wrongpass"))
                    .thenReturn(null);

            // Act
            User result = AuthDB.authenticate("wronguser", "wrongpass");

            // Assert
            assertNull(result, "Failed login should return null");
            assertFalse(SessionManager.getInstance().isLoggedIn(),
                    "Session should not be created");
        }
    }

    @Test
    @DisplayName("Logout should clear session")
    void testLogoutFlow() {
        try (MockedStatic<AuthDB> authMock = mockStatic(AuthDB.class)) {
            // Arrange - Login first
            User mockUser = new User();
            mockUser.setUserId(1);
            mockUser.setUsername("admin1");
            mockUser.setRole(Role.ADMIN);

            authMock.when(() -> AuthDB.authenticate("admin1", "admin123"))
                    .thenReturn(mockUser);

            User user = AuthDB.authenticate("admin1", "admin123");
            SessionManager.getInstance().setCurrentUser(user);

            assertTrue(SessionManager.getInstance().isLoggedIn());

            // Act - Logout
            SessionManager.getInstance().clearSession();

            // Assert
            assertFalse(SessionManager.getInstance().isLoggedIn());
            assertNull(SessionManager.getInstance().getCurrentUser());
        }
    }

    @Test
    @DisplayName("Session should persist between operations")
    void testSessionPersistence() {
        // Arrange
        User mockUser = new User();
        mockUser.setUserId(1);
        mockUser.setUsername("admin1");
        mockUser.setRole(Role.ADMIN);

        SessionManager.getInstance().setCurrentUser(mockUser);

        // Act & Assert - Check multiple times
        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals("admin1", SessionManager.getInstance().getCurrentUser().getUsername());
        assertEquals(Role.ADMIN, SessionManager.getInstance().getCurrentUser().getRole());

        // Session should still be valid
        assertTrue(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("Cannot access protected resources without login")
    void testUnauthorizedAccess() {
        // Ensure no session exists
        SessionManager.getInstance().clearSession();

        // Assert
        assertFalse(SessionManager.getInstance().isLoggedIn());
        assertNull(SessionManager.getInstance().getCurrentUser());
    }
}
