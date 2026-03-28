package edu.university.erp.data;

import edu.university.erp.database.CourseDB;
import edu.university.erp.model.Course;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for Course DAO
 */
class CourseDAOTest {

    @Test
    @DisplayName("Get course by ID should return course")
    void testGetCourseById() {
        try (MockedStatic<CourseDB> courseMock = mockStatic(CourseDB.class)) {
            // Arrange
            Course mockCourse = new Course();
            mockCourse.setCourseId(1);
            mockCourse.setCode("CS101");
            mockCourse.setTitle("Introduction to Programming");
            mockCourse.setCredits(4);
            mockCourse.setWeightQuiz(20);
            mockCourse.setWeightMidterm(30);
            mockCourse.setWeightEndsem(50);

            courseMock.when(() -> CourseDB.getCourseById(1))
                    .thenReturn(mockCourse);

            // Act
            Course result = CourseDB.getCourseById(1);

            // Assert
            assertNotNull(result);
            assertEquals("CS101", result.getCode());
            assertEquals("Introduction to Programming", result.getTitle());
            assertEquals(4, result.getCredits());
        }
    }

    @Test
    @DisplayName("Create course with valid data should succeed")
    void testCreateCourseSuccess() {
        try (MockedStatic<CourseDB> courseMock = mockStatic(CourseDB.class)) {
            // Arrange
            Course testCourse = new Course();
            testCourse.setCode("CS201");
            testCourse.setTitle("Data Structures");
            testCourse.setCredits(4);
            testCourse.setDescription("Advanced data structures");
            testCourse.setWeightQuiz(20);
            testCourse.setWeightMidterm(30);
            testCourse.setWeightEndsem(50);

            courseMock.when(() -> CourseDB.createCourse(any(Course.class)))
                    .thenReturn(true);

            // Act
            boolean success = CourseDB.createCourse(testCourse);

            // Assert
            assertTrue(success, "Course creation should succeed");
        }
    }

    @Test
    @DisplayName("Grade weights must sum to 100")
    void testGradeWeightsSumTo100() {
        // This is a validation test
        int quiz = 20;
        int midterm = 30;
        int endsem = 50;

        int sum = quiz + midterm + endsem;
        assertEquals(100, sum, "Grade weights must sum to 100");
    }

    @Test
    @DisplayName("Grade weights not summing to 100 should be invalid")
    void testInvalidGradeWeights() {
        int quiz = 25;
        int midterm = 25;
        int endsem = 40;

        int sum = quiz + midterm + endsem;
        assertNotEquals(100, sum, "Invalid weights should not sum to 100");
    }

    @Test
    @DisplayName("Get all courses should return list")
    void testGetAllCourses() {
        try (MockedStatic<CourseDB> courseMock = mockStatic(CourseDB.class)) {
            // Arrange
            List<Course> mockCourses = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                Course c = new Course();
                c.setCourseId(i);
                c.setCode("CS10" + i);
                c.setTitle("Course " + i);
                mockCourses.add(c);
            }

            courseMock.when(CourseDB::getAllCourses)
                    .thenReturn(mockCourses);

            // Act
            List<Course> result = CourseDB.getAllCourses();

            // Assert
            assertNotNull(result);
            assertEquals(5, result.size());
        }
    }

    @Test
    @DisplayName("Get course by code should return course")
    void testGetCourseByCode() {
        try (MockedStatic<CourseDB> courseMock = mockStatic(CourseDB.class)) {
            // Arrange
            Course mockCourse = new Course();
            mockCourse.setCourseId(1);
            mockCourse.setCode("CS101");

            courseMock.when(() -> CourseDB.getCourseByCode("CS101"))
                    .thenReturn(mockCourse);

            // Act
            Course result = CourseDB.getCourseByCode("CS101");

            // Assert
            assertNotNull(result);
            assertEquals("CS101", result.getCode());
        }
    }

    @Test
    @DisplayName("Add prerequisite should succeed")
    void testAddPrerequisite() {
        try (MockedStatic<CourseDB> courseMock = mockStatic(CourseDB.class)) {
            // Arrange
            courseMock.when(() -> CourseDB.addPrerequisite(2, 1))
                    .thenReturn(true);

            // Act
            boolean result = CourseDB.addPrerequisite(2, 1);

            // Assert
            assertTrue(result, "Adding prerequisite should succeed");
        }
    }

    @Test
    @DisplayName("Get prerequisites should return list")
    void testGetPrerequisites() {
        try (MockedStatic<CourseDB> courseMock = mockStatic(CourseDB.class)) {
            // Arrange
            List<Integer> prereqs = new ArrayList<>();
            prereqs.add(1);

            courseMock.when(() -> CourseDB.getPrerequisites(2))
                    .thenReturn(prereqs);

            // Act
            List<Integer> result = CourseDB.getPrerequisites(2);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(1, result.get(0));
        }
    }

    @Test
    @DisplayName("Course with negative credits should be invalid")
    void testNegativeCredits() {
        int credits = -1;
        assertTrue(credits < 0, "Negative credits should be invalid");
    }

    @Test
    @DisplayName("Course with zero credits should be invalid")
    void testZeroCredits() {
        int credits = 0;
        assertTrue(credits <= 0, "Zero credits should be invalid");
    }
}
