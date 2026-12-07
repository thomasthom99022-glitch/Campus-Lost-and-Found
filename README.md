# Campus Lost & Found Management System

A medium-level Java Swing + MySQL application for reporting lost/found belongings on campus.

## Requirements
- JDK 17 or later
- Apache Maven
- MySQL Server 8.x
- VS Code with Extension Pack for Java (or IntelliJ IDEA)

## Setup
1. Start MySQL.
2. Open `database.sql` in MySQL Workbench and execute it.
3. Open `src/main/java/com/campus/lostfound/DB.java` and enter your existing local MySQL username and password. The JDBC URL already includes `allowPublicKeyRetrieval=true` to address the MySQL public-key retrieval error. Do not run `database.sql` again if your existing `campus_lost_found` database and records are already present.
4. Open this folder in VS Code.
5. In the terminal run: `mvn clean compile`
6. Run: `mvn exec:java -Dexec.mainClass=com.campus.lostfound.Main`
   - If Maven reports that the exec plugin is unavailable, run `mvn package`, then launch `com.campus.lostfound.Main` from the Java Projects view.

## First administrator
1. Register a normal account in the application.
2. In MySQL Workbench execute (replace the email):
   `UPDATE campus_lost_found.users SET role='ADMIN' WHERE email='your-email@example.com';`
3. Log out and log in again. The Admin tab will appear.

## Interface refresh
- Navy-and-gold split login screen
- Sidebar navigation and dashboard overview
- Redesigned discovery, report, claims, and admin screens
- Existing MySQL tables and student/admin workflows retained

## Features
- Student registration and login
- Report lost and found items
- Search and filter open listings
- Submit claim requests
- Admin review of pending claims
- Item status management

## Notes
This is an academic demonstration project. Passwords are stored as plain text in this starter version to keep the database logic easy to understand. Do not use real passwords or deploy it with personal data. A production version should use salted password hashing, role-based authorization on every operation, input hardening, and audit logging.
