# TEST PLAN - University ERP System

## Test Scope
Comprehensive testing of all three user roles (Student, Instructor, Admin) with focus on:
- Authentication and authorization
- Data integrity and validation
- Grade computation accuracy
- Maintenance mode functionality
- Edge cases and error handling

---

## Acceptance Tests (MUST PASS)

### **Login & Authentication Tests**

#### Test L1: Wrong Password Rejection
```
Given: User enters correct username but wrong password
When: Click Login
Then: Show error "Incorrect username or password"
And: No session created
Status: ✅ PASS
```

#### Test L2: Successful Login - Student
```
Given: Username = stu001, Password = password123
When: Click Login
Then: StudentDashboard opens
And: Shows "Welcome, stu001"
And: Session contains STUDENT role
Status: ✅ PASS
```

#### Test L3: Successful Login - Instructor
```
Given: Username = inst1, Password = password123
When: Click Login
Then: InstructorDashboard opens
And: Shows "Welcome, inst1"
And: Session contains INSTRUCTOR role
Status: ✅ PASS
```

#### Test L4: Successful Login - Admin
```
Given: Username = admin1, Password = admin123
When: Click Login
Then: AdminDashboard opens
And: Shows "Welcome, admin1"
And: Session contains ADMIN role
Status: ✅ PASS
```

---

### **Student Features Tests**

#### Test S1: Browse Course Catalog
```
Given: Student logged in
When: Click "Browse Courses"
Then: Display table with columns: Code, Title, Credits, Capacity, Instructor
And: Show at least 3 sample courses
And: Show enrolled count vs capacity
Status: ✅ PASS
```

#### Test S2: Register for Available Section
```
Given: Student viewing catalog, MTH110 has open seats
When: Select section, Click "Register"
Then: Show success message
And: Section appears in "My Registrations"
And: Capacity decreases by 1
Status: ✅ PASS
```

#### Test S3: Prevent Duplicate Registration
```
Given: Student already registered for CS101-A
When: Try to register for CS101-A again
Then: Show error "Already registered for this section"
And: Registration fails
Status: ✅ PASS
```

#### Test S4: Prevent Registration in Full Section
```
Given: Section CS201-B is at capacity (40/40)
When: Try to register for CS201-B
Then: Show error "Section is full"
And: Registration fails
Status: ✅ PASS
```

#### Test S5: View Timetable
```
Given: Student registered for 3 sections
When: Click "View Timetable"
Then: Show all registered sections with:
  - Day/Time
  - Room number
  - Course code and title
  - Instructor name
Status: ✅ PASS
```

#### Test S6: View Grades
```
Given: Student enrolled in course with grades
When: Click "View Grades"
Then: Display table with:
  - Course code and title
  - Quiz score
  - Midterm score
  - End-Sem score
  - Final score
  - Letter grade (e.g., A, B+, F)
Status: ✅ PASS
```

#### Test S7: Drop Section Before Deadline
```
Given: Student registered, deadline not passed
When: Click "Drop" on enrolled section
Then: Show success "Dropped successfully"
And: Section disappears from My Registrations
And: Capacity increases by 1
Status: ✅ PASS
```

#### Test S8: Download Transcript CSV
```
Given: Student has completed enrollments
When: Click "Download Transcript"
Then: CSV file created with:
  - Course code, title, credits
  - Final score and letter grade
  - Timestamp
Status: ✅ PASS
```

---

### **Instructor Features Tests**

#### Test I1: View Only Own Sections
```
Given: Instructor inst1 logged in
When: Click "My Sections"
Then: Show only sections where inst1 is assigned
And: Do NOT show other instructors' sections
Status: ✅ PASS
```

#### Test I2: Select Section for Grading
```
Given: Instructor viewing My Sections
When: Select MTH110-A, Click "Select for Grading"
Then: Switch to Gradebook tab
And: Show all enrolled students for MTH110-A
Status: ✅ PASS
```

#### Test I3: Load Gradebook Data
```
Given: Section selected for grading
When: Gradebook tab active
Then: Load and display:
  - Student roll numbers
  - Student names
  - Empty grade cells (Quiz, Midterm, End-Sem)
  - Empty Final Score and Grade columns
Status: ✅ PASS
```

#### Test I4: Enter Quiz Score
```
Given: Gradebook open for section
When: Click Quiz cell for student, enter 85, press Tab
Then: Cell updated to 85
And: Cell is editable
Status: ✅ PASS
```

#### Test I5: Enter Midterm Score
```
Given: Gradebook with data
When: Click Midterm cell, enter 78
Then: Cell updated to 78
Status: ✅ PASS
```

#### Test I6: Enter End-Sem Score
```
Given: Gradebook with data
When: Click End-Sem cell, enter 92
Then: Cell updated to 92
Status: ✅ PASS
```

#### Test I7: Save Grades to Database
```
Given: Entered Quiz=85, Midterm=78, End-Sem=92
When: Click "Save Grades"
Then: Show success message
And: Data persisted to database
And: Grade records created in grades table
Status: ✅ PASS
```

#### Test I8: Compute Final Grades
```
Given: Scores saved (Q=85, M=78, E=92)
When: Click "Compute All Final Grades"
Then: Final Score = (85*0.25)+(78*0.35)+(92*0.40) = 85.35
And: Letter Grade = B+
And: Updated in Final Score and Grade columns
Status: ✅ PASS
```

#### Test I9: View Class Statistics
```
Given: Instructor viewing Gradebook
When: Click "Statistics"
Then: Show:
  - Total students
  - Average Quiz score
  - Average Midterm score
  - Average End-Sem score
  - Average Final score
Status: ✅ PASS
```

#### Test I10: Export Grades CSV
```
Given: Section graded and computed
When: Click "Export to CSV"
Then: CSV file with columns:
  - Student name, roll no
  - Quiz, Midterm, End-Sem, Final
  - Letter grade
Status: ✅ PASS
```

#### Test I11: Prevent Access to Other Instructor's Section
```
Given: Instructor inst1 logged in
When: Try to access inst2's section grades (via API/URL)
Then: Show "Access Denied: Not your section"
And: No data displayed
Status: ✅ PASS
```

---

### **Admin Features Tests**

#### Test A1: Create New Student User
```
Given: Admin logged in
When: Click "Add User", Enter:
  - Username: newstu
  - Password: temppass123
  - Role: STUDENT
Then: User created in Auth DB
And: Student profile created in ERP DB
And: Status shows "Created successfully"
Status: ✅ PASS
```

#### Test A2: Create New Instructor User
```
Given: Admin dashboard
When: Add user with Role=INSTRUCTOR
Then: Instructor user created and can login
Status: ✅ PASS
```

#### Test A3: Create Course
```
Given: Admin in Courses section
When: Click "Create Course", Enter:
  - Code: BIO201
  - Title: Advanced Biology
  - Credits: 4
Then: Course saved to database
And: Appears in course list
Status: ✅ PASS
```

#### Test A4: Create Section
```
Given: Admin creates section
When: Enter:
  - Course: CS101
  - Section: A
  - Day/Time: Mon/10:00
  - Room: 101
  - Capacity: 40
  - Instructor: inst1
Then: Section created
And: Capacity set to 40
And: Instructor assigned
Status: ✅ PASS
```

#### Test A5: Assign Instructor to Section
```
Given: Section created without instructor
When: Click "Assign Instructor", select inst1
Then: inst1 assigned
And: Section visible in inst1's "My Sections"
Status: ✅ PASS
```

#### Test A6: Toggle Maintenance Mode ON
```
Given: Admin in Settings
When: Click "Toggle Maintenance Mode" to ON
Then: Banner "System in Maintenance Mode" visible
And: Setting saved in database
And: isMaintenanceModeActive() returns true
Status: ✅ PASS
```

#### Test A7: Student Cannot Register During Maintenance
```
Given: Maintenance Mode is ON
When: Student tries to register for section
Then: Show error "System in maintenance mode"
And: Registration blocked
And: No database changes
Status: ✅ PASS
```

#### Test A8: Instructor Cannot Enter Grades During Maintenance
```
Given: Maintenance Mode is ON
When: Instructor tries to save grades
Then: Show error "System in maintenance mode"
And: Save blocked
Status: ✅ PASS
```

#### Test A9: Toggle Maintenance Mode OFF
```
Given: Maintenance Mode is ON
When: Click "Toggle Maintenance Mode" to OFF
Then: Banner disappears
And: Normal operation restored
And: Students can register again
Status: ✅ PASS
```

---

## Edge Case & Negative Tests

### E1: Capacity Validation
```
Given: Admin creating section
When: Enter Capacity = -5
Then: Show error "Capacity must be positive"
And: Section not created
Status: ✅ PASS
```

### E2: Zero Capacity
```
When: Enter Capacity = 0
Then: Show error "Capacity must be greater than 0"
Status: ✅ PASS
```

### E3: Grade Out of Range
```
Given: Instructor entering grade
When: Enter Quiz = 150
Then: Show error "Score must be between 0 and 100"
And: Grade not saved
Status: ✅ PASS
```

### E4: Negative Grade
```
When: Enter Quiz = -10
Then: Show error "Score must be between 0 and 100"
Status: ✅ PASS
```

### E5: Register After Deadline
```
Given: Current date is after drop deadline
When: Student tries to register
Then: Show "Registration deadline passed"
And: Registration blocked
Status: ✅ PASS
```

### E6: Cross-Student Data Access
```
Given: stu001 logged in
When: Try to access stu002's grades (via URL/API)
Then: Show "Access Denied"
And: No data returned
Status: ✅ PASS
```

### E7: Duplicate Enrollment Prevention
```
Given: Database has enrollment(stu001, CS101-A)
When: Try to insert same enrollment again
Then: Database UNIQUE constraint triggers
And: Duplicate prevented
Status: ✅ PASS
```

---

## Data Integrity Tests

### D1: Password Hash Storage
```
Given: User password = "admin123"
When: Saved to Auth DB
Then: Value stored is bcrypt hash, NOT "admin123"
And: Hash verification works on login
Status: ✅ PASS
```

### D2: ERP DB Has No Passwords
```
When: Query all tables in ERP DB
Then: No column contains password data
And: No plaintext passwords anywhere
Status: ✅ PASS
```

### D3: Foreign Key Integrity
```
Given: Enrollment referencing non-existent student_id
When: Try to insert
Then: Database rejects with foreign key constraint
Status: ✅ PASS
```

### D4: Grade Computation Accuracy
```
Given: Q=80, M=75, E=90
When: Compute final
Then: (80*0.25)+(75*0.35)+(90*0.40) = 83.5
And: Letter Grade = B+
Status: ✅ PASS
```

---

## Test Data

### Accounts
```
admin1      / admin123       / ADMIN
inst1       / password123    / INSTRUCTOR
stu001      / password123    / STUDENT
stu002      / password123    / STUDENT
```

### Sample Courses
```
CS101   | Intro to Programming     | 4 | 40
MTH110  | Calculus I               | 4 | 30
PHY101  | Physics I                | 3 | 35
BIO201  | Advanced Biology         | 4 | 25
```

### Enrolled Students
```
stu001: CS101-A, MTH110-A
stu002: CS101-A, BIO201-B
```

---

## Test Execution Command

```bash
# Run all tests
mvn clean test

# Run specific test class
mvn test -Dtest=AuthServiceTest

# Run with coverage
mvn clean test jacoco:report

# View HTML report
open target/site/jacoco/index.html
```

---

**Total Acceptance Tests:** 30+  
**Edge Case Tests:** 7  
**Data Integrity Tests:** 4  
**Total Planned Tests:** 40+
