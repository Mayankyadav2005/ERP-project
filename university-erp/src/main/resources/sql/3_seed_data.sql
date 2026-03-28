-- ======================================
-- SEED DATA
-- Sample data with 250 students
-- ======================================

USE auth_db;

-- Insert sample users in Auth DB
-- Password for all users: "password123"
-- Bcrypt hash: $2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5lXy0pUGqF5ZG

-- 1 Admin (already created in schema)
-- 2 Instructors
INSERT IGNORE INTO users_auth (username, password_hash, role, status) VALUES
('inst1', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5lXy0pUGqF5ZG', 'INSTRUCTOR', 'ACTIVE'),
('inst2', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5lXy0pUGqF5ZG', 'INSTRUCTOR', 'ACTIVE');

-- 250 Students (stu001 to stu250)
INSERT IGNORE INTO users_auth (username, password_hash, role, status) 
SELECT 
    CONCAT('stu', LPAD(n, 3, '0')) as username,
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5lXy0pUGqF5ZG' as password_hash,
    'STUDENT' as role,
    'ACTIVE' as status
FROM (
    SELECT @row := @row + 1 as n
    FROM (SELECT 0 UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 
          UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) t1,
         (SELECT 0 UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 
          UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) t2,
         (SELECT 0 UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 
          UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) t3,
         (SELECT @row := 0) r
    WHERE @row < 250
) numbers;

-- ======================================
USE erp_db;

-- Instructors
INSERT IGNORE INTO instructors (user_id, first_name, last_name, email, department) VALUES
(2, 'John', 'Smith', 'john.smith@university.edu', 'Computer Science'),
(3, 'Sarah', 'Johnson', 'sarah.johnson@university.edu', 'Mathematics');

-- Students (250 students)
INSERT IGNORE INTO students (user_id, roll_no, first_name, last_name, email, program, year)
SELECT 
    user_id,
    CONCAT('2024CSE', LPAD(user_id - 3, 3, '0')) as roll_no,
    CONCAT('Student', user_id - 3) as first_name,
    'Lastname' as last_name,
    CONCAT('student', user_id - 3, '@university.edu') as email,
    CASE 
        WHEN (user_id - 3) % 4 = 1 THEN 'B.Tech Computer Science'
        WHEN (user_id - 3) % 4 = 2 THEN 'B.Tech Artificial Intelligence'
        WHEN (user_id - 3) % 4 = 3 THEN 'B.Tech Data Science'
        ELSE 'B.Tech Computer Engineering'
    END as program,
    CASE 
        WHEN (user_id - 3) % 4 = 0 THEN 1
        WHEN (user_id - 3) % 4 = 1 THEN 2
        WHEN (user_id - 3) % 4 = 2 THEN 3
        ELSE 4
    END as year
FROM auth_db.users_auth
WHERE role = 'STUDENT'
ORDER BY user_id;

-- Courses (5 courses)
INSERT INTO courses (code, title, credits, description, weight_quiz, weight_midterm, weight_endsem) VALUES
('CS101', 'Introduction to Programming', 4, 'Fundamentals of programming using Java', 20, 30, 50),
('CS201', 'Data Structures and Algorithms', 4, 'Core data structures and algorithm design', 20, 30, 50),
('CS301', 'Database Management Systems', 3, 'Relational databases and SQL', 25, 25, 50),
('MATH101', 'Calculus I', 3, 'Differential and integral calculus', 20, 30, 50),
('MATH201', 'Linear Algebra', 3, 'Matrices, vector spaces, and linear transformations', 20, 30, 50);

-- Prerequisites (simple example)
INSERT INTO course_prerequisites (course_id, prerequisite_course_id) VALUES
(2, 1),  -- CS201 requires CS101
(3, 2);  -- CS301 requires CS201

-- Sections (2 sections per course = 10 sections total)
-- CS101 Sections
INSERT INTO sections (course_id, section_name, semester, year, day_time, room, capacity, enrolled_count) VALUES
(1, 'A', 'SPRING', 2025, 'Mon/Wed 09:00-10:30', 'Room 101', 60, 0),
(1, 'B', 'SPRING', 2025, 'Tue/Thu 11:00-12:30', 'Room 102', 60, 0);

-- CS201 Sections
INSERT INTO sections (course_id, section_name, semester, year, day_time, room, capacity, enrolled_count) VALUES
(2, 'A', 'SPRING', 2025, 'Mon/Wed 11:00-12:30', 'Room 103', 50, 0),
(2, 'B', 'SPRING', 2025, 'Tue/Thu 14:00-15:30', 'Room 104', 50, 0);

-- CS301 Sections
INSERT INTO sections (course_id, section_name, semester, year, day_time, room, capacity, enrolled_count) VALUES
(3, 'A', 'SPRING', 2025, 'Mon/Wed 14:00-15:30', 'Room 105', 40, 0),
(3, 'B', 'SPRING', 2025, 'Tue/Thu 09:00-10:30', 'Room 106', 40, 0);

-- MATH101 Sections
INSERT INTO sections (course_id, section_name, semester, year, day_time, room, capacity, enrolled_count) VALUES
(4, 'A', 'SPRING', 2025, 'Mon/Wed/Fri 10:00-11:00', 'Room 201', 70, 0),
(4, 'B', 'SPRING', 2025, 'Tue/Thu 15:30-17:00', 'Room 202', 70, 0);

-- MATH201 Sections
INSERT INTO sections (course_id, section_name, semester, year, day_time, room, capacity, enrolled_count) VALUES
(5, 'A', 'SPRING', 2025, 'Mon/Wed 15:30-17:00', 'Room 203', 60, 0),
(5, 'B', 'SPRING', 2025, 'Tue/Thu 10:00-11:30', 'Room 204', 60, 0);

-- Assign instructors to sections
-- Instructor 1 (John Smith) teaches CS courses
INSERT INTO section_instructors (section_id, instructor_id) VALUES
(1, 1),  -- CS101 A
(2, 1),  -- CS101 B
(3, 1),  -- CS201 A
(4, 1),  -- CS201 B
(5, 1),  -- CS301 A
(6, 1);  -- CS301 B

-- Instructor 2 (Sarah Johnson) teaches Math courses
INSERT INTO section_instructors (section_id, instructor_id) VALUES
(7, 2),  -- MATH101 A
(8, 2),  -- MATH101 B
(9, 2),  -- MATH201 A
(10, 2); -- MATH201 B

-- Sample enrollments (enroll first 50 students in various sections)
-- Distribute students across sections
INSERT INTO enrollments (student_id, section_id, enrollment_date, status)
SELECT 
    s.student_id,
    ((s.student_id - 1) % 10) + 1 as section_id,
    '2025-01-15' as enrollment_date,
    'ENROLLED' as status
FROM students s
WHERE s.student_id <= 50;

-- Update enrolled counts
UPDATE sections s
SET enrolled_count = (
    SELECT COUNT(*) 
    FROM enrollments e 
    WHERE e.section_id = s.section_id AND e.status = 'ENROLLED'
);

-- Sample grades for first 10 enrolled students
INSERT INTO grades (enrollment_id, component, score, max_score)
SELECT 
    e.enrollment_id,
    'QUIZ' as component,
    FLOOR(60 + RAND() * 40) as score,
    100 as max_score
FROM enrollments e
WHERE e.enrollment_id <= 10;

INSERT INTO grades (enrollment_id, component, score, max_score)
SELECT 
    e.enrollment_id,
    'MIDTERM' as component,
    FLOOR(50 + RAND() * 50) as score,
    100 as max_score
FROM enrollments e
WHERE e.enrollment_id <= 10;

INSERT INTO grades (enrollment_id, component, score, max_score)
SELECT 
    e.enrollment_id,
    'ENDSEM' as component,
    FLOOR(55 + RAND() * 45) as score,
    100 as max_score
FROM enrollments e
WHERE e.enrollment_id <= 10;

-- Compute final grades for those 10 students
INSERT INTO final_grades (enrollment_id, final_score, letter_grade)
SELECT 
    e.enrollment_id,
    (
        COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'QUIZ'), 0) * 0.20 +
        COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'MIDTERM'), 0) * 0.30 +
        COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'ENDSEM'), 0) * 0.50
    ) as final_score,
    CASE 
        WHEN (
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'QUIZ'), 0) * 0.20 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'MIDTERM'), 0) * 0.30 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'ENDSEM'), 0) * 0.50
        ) >= 90 THEN 'A'
        WHEN (
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'QUIZ'), 0) * 0.20 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'MIDTERM'), 0) * 0.30 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'ENDSEM'), 0) * 0.50
        ) >= 80 THEN 'B+'
        WHEN (
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'QUIZ'), 0) * 0.20 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'MIDTERM'), 0) * 0.30 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'ENDSEM'), 0) * 0.50
        ) >= 70 THEN 'B'
        WHEN (
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'QUIZ'), 0) * 0.20 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'MIDTERM'), 0) * 0.30 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'ENDSEM'), 0) * 0.50
        ) >= 60 THEN 'C+'
        WHEN (
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'QUIZ'), 0) * 0.20 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'MIDTERM'), 0) * 0.30 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'ENDSEM'), 0) * 0.50
        ) >= 50 THEN 'C'
        WHEN (
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'QUIZ'), 0) * 0.20 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'MIDTERM'), 0) * 0.30 +
            COALESCE((SELECT score FROM grades WHERE enrollment_id = e.enrollment_id AND component = 'ENDSEM'), 0) * 0.50
        ) >= 40 THEN 'D'
        ELSE 'F'
    END as letter_grade
FROM enrollments e
WHERE e.enrollment_id <= 10;

-- Summary
SELECT 'Seed data loaded successfully!' AS message;
SELECT COUNT(*) AS total_students FROM students;
SELECT COUNT(*) AS total_instructors FROM instructors;
SELECT COUNT(*) AS total_courses FROM courses;
SELECT COUNT(*) AS total_sections FROM sections;
SELECT COUNT(*) AS total_enrollments FROM enrollments;

-- Default credentials summary
SELECT '=== DEFAULT LOGIN CREDENTIALS ===' AS info;
SELECT 'Admin: username=admin1, password=admin123' AS admin_credentials;
SELECT 'Instructor 1: username=inst1, password=password123' AS instructor1_credentials;
SELECT 'Instructor 2: username=inst2, password=password123' AS instructor2_credentials;
SELECT 'Student: username=stu001 to stu250, password=password123' AS student_credentials;
