# UNIVERSITY ERP SYSTEM 

A complete University ERP built using Java (Swing), MySQL, and Maven.  
The system supports Admin, Instructor, and Student roles with clean database separation, authentication, grading workflows, course registration, maintenance mode, and transcript export.

This document explains the system architecture, database setup, and features.

---
# Project Structure

204339_2024377_ERP SUBMISSION
├── design folder
├── PROJECT_REPORT.md
├── TEST_PLAN.md
├── UNIVERSITY ERP SYSTEM.docx
├── WhatsApp Video 2025-11-29 at 00.5…

university-erp  
├── .vscode  
├── docs  
│   ├── diagrams  
│   ├── report.md  
│   └── test_plan.md  
│
├── src  
│   ├── main  
│   │   ├── java  
│   │   │   └── edu  
│   │   │       └── university  
│   │   │           └── erp  
│   │   │               ├── database  
│   │   │               ├── model  
│   │   │               ├── service  
│   │   │               ├── ui  
│   │   │               ├── util  
│   │   │               └── Main.java  
│   │   │
│   │   └── resources  
│   │       ├── sql  
│   │       └── application.properties  
│   │
│   └── test  
│       └── java  
│           └── edu  
│               └── university  
│                   └── erp  
│
├── target  
│
├── .gitignore  
├── dependency-reduced-pom.xml  
├── HOW_TO_RUN.md  
├── pom.xml  
└── README.md

---

# Technologies Used

•⁠  ⁠Programming Language: Java 17+  
•⁠  ⁠UI Framework: Java Swing  
•⁠  ⁠Build Tool: Maven  
•⁠  ⁠Database: MySQL 8.x  
•⁠  ⁠Connection Pool: HikariCP  
•⁠  ⁠Password Hashing: jBCrypt (bcrypt)  

---

# Two-Database Architecture

The system uses two separate databases:

## 1. Authentication Database (⁠ auth_db ⁠)

Stores:
•⁠  ⁠username  
•⁠  ⁠password_hash (bcrypt)  
•⁠  ⁠role (STUDENT, INSTRUCTOR, ADMIN)  
•⁠  ⁠status (ACTIVE, LOCKED, INACTIVE)  
•⁠  ⁠failed_login_attempts  
•⁠  ⁠last_login  

Contains only authentication-related data.

## 2. ERP Database (⁠ erp_db ⁠)

Stores:
•⁠  ⁠students  
•⁠  ⁠instructors  
•⁠  ⁠courses  
•⁠  ⁠sections  
•⁠  ⁠enrollments  
•⁠  ⁠grades  
•⁠  ⁠settings (maintenance mode)  

All academic and operational data is stored here.

---

# Installation Guide (Windows)

## Step 1: Install Java
Verify installation:
java -version

Must show Java 17 or above.

## Step 2: Install MySQL 8.x
Use credentials:
•⁠  ⁠username: root  
•⁠  ⁠password: 12345  

## Step 3: Create Databases and Load Data

Run the following SQL files in order through MySQL Workbench:

1.⁠ ⁠⁠ 1_auth_db_schema.sql ⁠  
2.⁠ ⁠⁠ 2_erp_db_schema.sql ⁠  
3.⁠ ⁠⁠ 3_seed_data.sql ⁠  

This will automatically create:
•⁠  ⁠auth_db  
•⁠  ⁠erp_db  
•⁠  ⁠sample users  
•⁠  ⁠sample courses and sections  

## Step 4: Configure Application

Open: src/main/resources/application.properties

Ensure:

auth.db.url=jdbc:mysql://localhost:3306/auth_db
auth.db.username=root
auth.db.password=12345

erp.db.url=jdbc:mysql://localhost:3306/erp_db
erp.db.username=root
erp.db.password=12345


---

# Default Login Credentials

## Admin
•⁠  ⁠Username: admin1  
•⁠  ⁠Password: admin123  

## Instructors
•⁠  ⁠inst1 / password123  
•⁠  ⁠inst2 / password123  

## Students
•⁠  ⁠stu001 to stu250  
•⁠  ⁠password: password123  

---

# Features

## Admin Features
•⁠  ⁠Create users (students, instructors, admins)  
•⁠  ⁠Create courses  
•⁠  ⁠Create sections  
•⁠  ⁠Assign instructors  
•⁠  ⁠Toggle maintenance mode  
•⁠  ⁠Manage semester settings  

## Instructor Features
•⁠  ⁠View assigned sections  
•⁠  ⁠Create assessment components  
•⁠  ⁠Enter quiz/midterm/endsem scores  
•⁠  ⁠Compute final grade  
•⁠  ⁠View class statistics  

## Student Features
•⁠  ⁠View course catalog  
•⁠  ⁠Register for a course  
•⁠  ⁠Prevent duplicate registration  
•⁠  ⁠Enforce capacity limits  
•⁠  ⁠Drop course  
•⁠  ⁠View timetable  
•⁠  ⁠View grades  
•⁠  ⁠Download transcript  

---

# Maintenance Mode

When maintenance mode is enabled:
•⁠  ⁠Students cannot register or drop  
•⁠  ⁠Instructors cannot edit grades  
•⁠  ⁠The system becomes read-only  
•⁠  ⁠A maintenance banner is displayed  

Admin can toggle this on/off via the settings screen.

---

# Login Lockout Security

Security rule:
•⁠  ⁠After five incorrect attempts, any account becomes LOCKED.

To unlock admin manually:

UPDATE auth_db.users_auth
SET status='ACTIVE', failed_login_attempts=0
WHERE username='admin1';


This ensures no permanent lock issues.

---

# Acceptance Tests (As Required)

## Login Tests
•⁠  ⁠Invalid password is rejected  
•⁠  ⁠Correct role receives correct dashboard  

## Student Tests
•⁠  ⁠View catalog  
•⁠  ⁠Register section  
•⁠  ⁠Attempt duplicate registration  
•⁠  ⁠Attempt registration in full section  
•⁠  ⁠Drop section  
•⁠  ⁠View timetable  
•⁠  ⁠View grades  
•⁠  ⁠Export transcript  

## Instructor Tests
•⁠  ⁠View assigned sections only  
•⁠  ⁠Add component scores  
•⁠  ⁠Compute final grade  
•⁠  ⁠View class statistics  

## Admin Tests
•⁠  ⁠Create student  
•⁠  ⁠Create instructor  
•⁠  ⁠Create course  
•⁠  ⁠Create section  
•⁠  ⁠Assign instructor  
•⁠  ⁠Toggle maintenance mode  

## Data Integrity Tests
•⁠  ⁠Capacity enforcement  
•⁠  ⁠Duplicate prevention  
•⁠  ⁠Role-based restrictions  
•⁠  ⁠Read-only state in maintenance mode  

---

# End of README.md