# HOW TO RUN — UNIVERSITY ERP SYSTEM

This document explains how to run the University ERP System on **any operating system** (Windows, macOS, or Linux).  
It includes the required installations, environment setup, database creation, configuration, and execution steps.

The instructions assume the user has **no existing tools installed**.

---

# 1. System Requirements

To run the ERP, the following software must be installed:

1. Java Development Kit (JDK) 17 or higher  
2. MySQL Server 8.x  
3. MySQL Workbench (optional but recommended)  
4. Maven (optional for rebuilding the JAR)

The ERP runs via a prebuilt JAR file:
target/erp-system-1.0.0.jar

---

# 2. Install Java (Windows, macOS, Linux)

The ERP requires **Java 17 or newer** (Java 25 is also fully supported).

## 2.1 Install Java on Windows

1. Download Java from:
   https://adoptium.net or https://oracle.com/java
2. Install the JDK normally.
3. Verify installation: java -version

Expected output (example):

openjdk version "17.x.x" or "25.x.x"

If this command fails, restart your system and try again.

---

## 2.2 Install Java on macOS

1. Install Homebrew (if not installed):

/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

2. Install Java:

brew install openjdk@17


---

## 2.3 Install Java on Linux (Ubuntu/Debian)

sudo apt update
sudo apt install openjdk-17-jdk
java -version


For RedHat/Fedora:

sudo dnf install java-17-openjdk


---

# 3. Install MySQL Server (Windows, macOS, Linux)

The ERP uses **MySQL 8.x**.

---

## 3.1 Install MySQL on Windows

1. Download MySQL Installer from:
   https://dev.mysql.com/downloads/installer/
2. During setup, choose:
   - MySQL Server  
   - MySQL Workbench
3. When prompted, set:
   - Username: `root`
   - Password: `12345`

Verify installation:

Open Command Prompt:
mysql --version

---

## 3.2 Install MySQL on macOS

If you have Homebrew:

brew install mysql
brew services start mysql

Then set the root password:
mysql_secure_installation

---

## 3.3 Install MySQL on Linux

Ubuntu/Debian:
sudo apt update
sudo apt install mysql-server
sudo systemctl start mysql
sudo mysql_secure_installation

Fedora/RHEL:
sudo dnf install @mysql
sudo systemctl start mysqld

Verify:
mysql --version

---

# 4. Access MySQL and Create Databases

You must load **three SQL files** included in the project:

- `1_auth_db_schema.sql`
- `2_erp_db_schema.sql`
- `3_seed_data.sql`

These files create:

- `auth_db` (authentication and login data)
- `erp_db` (students, instructors, courses, sections, grades, etc.)

---

## 4.1 Open MySQL Terminal

Windows:
mysql -u root -p

macOS/Linux:
sudo mysql -u root -p

Enter password: `12345` (or your chosen password)

---

## 4.2 Execute SQL Files

Option A: Using MySQL Workbench  
Option B: Using command line

### Using MySQL Workbench

1. Open Workbench  
2. Connect to Local Instance  
3. Open SQL Editor  
4. From menu: File → Open SQL Script  
5. Load & execute each file in this order:

1_auth_db_schema.sql
2_erp_db_schema.sql
3_seed_data.sql

Click Run.

---

### Using Command Line

Navigate to folder containing the SQL files:

Windows:

cd "...\university-erp-final\university-erp\src\main\resources\sql"

macOS/Linux:

cd /path/to/project/university-erp/src/main/resources/sql

Run:

mysql -u root -p < 1_auth_db_schema.sql
mysql -u root -p < 2_erp_db_schema.sql
mysql -u root -p < 3_seed_data.sql

---

# 5. Configure Application

Open:
src/main/resources/application.properties

Ensure the following:

auth.db.url=jdbc:mysql://localhost:3306/auth_db
auth.db.username=root
auth.db.password=12345

erp.db.url=jdbc:mysql://localhost:3306/erp_db
erp.db.username=root
erp.db.password=12345

If your MySQL username/password differ, update them here.

---

# 6. Running the ERP Application

The runnable JAR is located at:
target/erp-system-1.0.0.jar

You can run it on any OS using:

java -jar target/erp-system-1.0.0.jar

---

## 6.1 Running on Windows

Example:

N:
cd "N:\IIITD\Semester 3\AP\Project\university-erp-final\university-erp"
java -jar target\erp-system-1.0.0.jar

---

## 6.2 Running on macOS / Linux

Example:

cd /path/to/university-erp
java -jar target/erp-system-1.0.0.jar

If permission error occurs:

chmod +x target/erp-system-1.0.0.jar

---

# 7. Default Login Credentials

## Admin
Username: admin1
Password: admin123

## Instructors
inst1 / password123
inst2 / password123

## Students
stu001 to stu250
Password: password123

---

# 8. If Admin Account Gets Locked

If the admin enters incorrect password five times, the system marks the account as LOCKED.

To unlock:

Open MySQL:

mysql -u root -p
USE auth_db;

UPDATE users_auth
SET status='ACTIVE', failed_login_attempts=0
WHERE username='admin1';

---

# 9. Rebuilding the Project (Optional)

If you want to rebuild:

1. Install Maven (only if needed):

Windows/macOS/Linux:
mvn -version

If not installed:
https://maven.apache.org/download.cgi

2. Build the project:

mvn clean package

New JAR will appear in:
target/erp-system-1.0.0.jar

---

# 10. Troubleshooting

## MySQL not found
Run:
mysql --version

If not installed, reinstall using instructions above.

## Java not found

java -version

If missing, reinstall JDK.

## Database connection error
Check:

- MySQL is running
- Username/password correct
- application.properties matches your MySQL credentials

## JAR not starting
Try:
java -jar target/erp-system-1.0.0.jar

If permission denied (mac/Linux):
chmod +x target/erp-system-1.0.0.jar

---

# End of HOW_TO_RUN.md