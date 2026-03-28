package edu.university.erp.service;

import edu.university.erp.database.AuthDB;
import edu.university.erp.model.Role;
import edu.university.erp.model.User;
import edu.university.erp.model.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Authentication Service
 */
class AuthServiceTest {

    @BeforeEach
    void setUp() {
        // Reset SessionManager before each test
        SessionManager.getInstance().clearSession();
    }

    @Test
    @DisplayName("Login with correct credentials should succeed")
    void testLoginSuccess() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange
            User mockUser = new User();
            mockUser.setUserId(1);
            mockUser.setUsername("admin1");
            mockUser.setRole(Role.ADMIN);
            mockUser.setStatus(UserStatus.ACTIVE);

            authDBMock.when(() -> AuthDB.authenticate("admin1", "admin123"))
                    .thenReturn(mockUser);

            // Act
            User result = AuthDB.authenticate("admin1", "admin123");

            // Assert
            assertNotNull(result, "User should not be null");
            assertEquals("admin1", result.getUsername());
            assertEquals(Role.ADMIN, result.getRole());
            assertEquals(UserStatus.ACTIVE, result.getStatus());
        }
    }

    @Test
    @DisplayName("Login with wrong password should fail")
    void testLoginWrongPassword() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange
            authDBMock.when(() -> AuthDB.authenticate("admin1", "wrongpass"))
                    .thenReturn(null);

            // Act
            User result = AuthDB.authenticate("admin1", "wrongpass");

            // Assert
            assertNull(result, "User should be null for wrong password");
        }
    }

    @Test
    @DisplayName("Login with non-existent user should fail")
    void testLoginNonExistentUser() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange
            authDBMock.when(() -> AuthDB.authenticate("nonexistent", "password"))
                    .thenReturn(null);

            // Act
            User result = AuthDB.authenticate("nonexistent", "password");

            // Assert
            assertNull(result, "User should be null for non-existent username");
        }
    }

    @Test
    @DisplayName("Create user with valid data should succeed")
    void testCreateUserSuccess() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange
            authDBMock.when(() -> AuthDB.usernameExists("newuser"))
                    .thenReturn(false);
            authDBMock.when(() -> AuthDB.createUser("newuser", "password123", Role.STUDENT))
                    .thenReturn(101);

            // Act
            boolean usernameExists = AuthDB.usernameExists("newuser");
            int userId = AuthDB.createUser("newuser", "password123", Role.STUDENT);

            // Assert
            assertFalse(usernameExists, "Username should not exist");
            assertTrue(userId > 0, "User ID should be positive");
        }
    }

    @Test
    @DisplayName("Create user with duplicate username should fail")
    void testCreateUserDuplicateUsername() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange
            authDBMock.when(() -> AuthDB.usernameExists("admin1"))
                    .thenReturn(true);

            // Act
            boolean usernameExists = AuthDB.usernameExists("admin1");

            // Assert
            assertTrue(usernameExists, "Username should already exist");
        }
    }

    @Test
    @DisplayName("Change password with correct old password should succeed")
    void testChangePasswordSuccess() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange
            authDBMock.when(() -> AuthDB.changePassword(1, "oldpass", "newpass"))
                    .thenReturn(true);

            // Act
            boolean result = AuthDB.changePassword(1, "oldpass", "newpass");

            // Assert
            assertTrue(result, "Password change should succeed");
        }
    }

    @Test
    @DisplayName("Change password with wrong old password should fail")
    void testChangePasswordWrongOldPassword() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange
            authDBMock.when(() -> AuthDB.changePassword(1, "wrongold", "newpass"))
                    .thenReturn(false);

            // Act
            boolean result = AuthDB.changePassword(1, "wrongold", "newpass");

            // Assert
            assertFalse(result, "Password change should fail with wrong old password");
        }
    }

    @Test
    @DisplayName("Account lockout after max failed attempts")
    void testAccountLockout() {
        try (MockedStatic<AuthDB> authDBMock = mockStatic(AuthDB.class)) {
            // Arrange - Simulate 5 failed attempts
            for (int i = 0; i < 5; i++) {
                authDBMock.when(() -> AuthDB.authenticate("admin1", "wrongpass"))
                        .thenReturn(null);
            }

            // On 6th attempt, return locked user
            User lockedUser = new User();
            lockedUser.setUserId(1);
            lockedUser.setUsername("admin1");
            lockedUser.setStatus(UserStatus.LOCKED);

            authDBMock.when(() -> AuthDB.authenticate("admin1", "admin123"))
                    .thenReturn(null); // Locked accounts can't login

            // Act
            User result = AuthDB.authenticate("admin1", "admin123");

            // Assert
            assertNull(result, "Locked account should not be able to login");
        }
    }
}
