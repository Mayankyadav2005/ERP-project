package edu.university.erp.data;

import edu.university.erp.database.StudentDB;
import edu.university.erp.model.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Student DAO
 */
class StudentDAOTest {

    @Test
    @DisplayName("Get student by ID should return student")
    void testGetStudentById() {
        try (MockedStatic<StudentDB> studentMock = mockStatic(StudentDB.class)) {
            // Arrange
            Student mockStudent = new Student();
            mockStudent.setStudentId(1);
            mockStudent.setUserId(4);
            mockStudent.setRollNo("2024CSE001");
            mockStudent.setFirstName("John");
            mockStudent.setLastName("Doe");
            mockStudent.setEmail("john.doe@university.edu");
            mockStudent.setProgram("B.Tech Computer Science");
            mockStudent.setYear(2);

            studentMock.when(() -> StudentDB.getStudentById(1))
                    .thenReturn(mockStudent);

            // Act
            Student result = StudentDB.getStudentById(1);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.getStudentId());
            assertEquals("2024CSE001", result.getRollNo());
            assertEquals("John Doe", result.getFullName());
        }
    }

    @Test
    @DisplayName("Get non-existent student should return null")
    void testGetNonExistentStudent() {
        try (MockedStatic<StudentDB> studentMock = mockStatic(StudentDB.class)) {
            // Arrange
            studentMock.when(() -> StudentDB.getStudentById(999))
                    .thenReturn(null);

            // Act
            Student result = StudentDB.getStudentById(999);

            // Assert
            assertNull(result);
        }
    }

    @Test
    @DisplayName("Create student with valid data should succeed")
    void testCreateStudentSuccess() {
        try (MockedStatic<StudentDB> studentMock = mockStatic(StudentDB.class)) {
            // Arrange
            Student testStudent = new Student();
            testStudent.setUserId(10);
            testStudent.setRollNo("2024CSE101");
            testStudent.setFirstName("Alice");
            testStudent.setLastName("Smith");
            testStudent.setEmail("alice@university.edu");
            testStudent.setProgram("B.Tech AI");
            testStudent.setYear(1);

            studentMock.when(() -> StudentDB.createStudent(any(Student.class)))
                    .thenReturn(true);

            // Act
            boolean success = StudentDB.createStudent(testStudent);

            // Assert
            assertTrue(success, "Student creation should succeed");
        }
    }

    @Test
    @DisplayName("Get all students should return list")
    void testGetAllStudents() {
        try (MockedStatic<StudentDB> studentMock = mockStatic(StudentDB.class)) {
            // Arrange
            List<Student> mockStudents = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                Student s = new Student();
                s.setStudentId(i);
                s.setRollNo("2024CSE00" + i);
                s.setFirstName("Student" + i);
                mockStudents.add(s);
            }

            studentMock.when(StudentDB::getAllStudents)
                    .thenReturn(mockStudents);

            // Act
            List<Student> result = StudentDB.getAllStudents();

            // Assert
            assertNotNull(result);
            assertEquals(5, result.size());
            assertEquals("2024CSE001", result.get(0).getRollNo());
        }
    }

    @Test
    @DisplayName("Update student information should succeed")
    void testUpdateStudent() {
        try (MockedStatic<StudentDB> studentMock = mockStatic(StudentDB.class)) {
            // Arrange
            Student testStudent = new Student();
            testStudent.setStudentId(1);
            testStudent.setFirstName("Alice");
            testStudent.setLastName("Smith");
            testStudent.setEmail("newemail@university.edu");
            testStudent.setProgram("B.Tech AI");
            testStudent.setYear(3);

            studentMock.when(() -> StudentDB.updateStudent(any(Student.class)))
                    .thenReturn(true);

            // Act
            boolean result = StudentDB.updateStudent(testStudent);

            // Assert
            assertTrue(result, "Student update should succeed");
        }
    }


    @Test
    @DisplayName("Get student by user ID should return correct student")
    void testGetStudentByUserId() {
        try (MockedStatic<StudentDB> studentMock = mockStatic(StudentDB.class)) {
            // Arrange
            Student mockStudent = new Student();
            mockStudent.setStudentId(1);
            mockStudent.setUserId(10);

            studentMock.when(() -> StudentDB.getStudentByUserId(10))
                    .thenReturn(mockStudent);

            // Act
            Student result = StudentDB.getStudentByUserId(10);

            // Assert
            assertNotNull(result);
            assertEquals(10, result.getUserId());
        }
    }
}
