TEST PLAN - University ERP System
Test Scope
Comprehensive testing of all three user roles (Student, Instructor, Admin) with focus on:

Authentication and authorization

Data integrity and validation

Grade computation accuracy

Maintenance mode functionality

Edge cases and error handling

Acceptance Tests (MUST PASS)
Login & Authentication Tests

Test L1: Wrong Password Rejection

text
Given: User enters correct username but wrong password
When: Click Login
Then: Show error "Incorrect username or password"
And: No session created
Status: ✅ PASS
Test L2: Successful Login - Student

text
Given: Username = stu001, Password = password123
When: Click Login
Then: StudentDashboard opens
And: Shows "Welcome, stu001"
And: Session contains STUDENT role
Status: ✅ PASS
Test L3: Successful Login - Instructor

text
Given: Username = inst1, Password = password123
When: Click Login
Then: InstructorDashboard opens
And: Shows "Welcome, inst1"
And: Session contains INSTRUCTOR role
Status: ✅ PASS
Test L4: Successful Login - Admin

text
Given: Username = admin1, Password = admin123
When: Click Login
Then: AdminDashboard opens
And: Shows "Welcome, admin1"
And: Session contains ADMIN role
Status: ✅ PASS
Student Features Tests

Test S1: Browse Course Catalog

text
Given: Student logged in
When: Click "Browse Courses"
Then: Display table with columns: Code, Title, Credits, Capacity, Instructor
And: Show at least 3 sample courses
And: Show enrolled count vs capacity
Status: ✅ PASS
Test S2: Register for Available Section

text
Given: Student viewing catalog, MTH110 has open seats
When: Select section, Click "Register"
Then: Show success message
And: Section appears in "My Registrations"
And: Capacity decreases by 1
Status: ✅ PASS
Test S3: Prevent Duplicate Registration

text
Given: Student already registered for CS101-A
When: Try to register for CS101-A again
Then: Show error "Already registered for 