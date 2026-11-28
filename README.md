# Campus Lost-and-Found Management System

## 1. Project Overview

A Java Swing application that allows students to 
report lost and found items, search for belongings, 
submit ownership claims, and track claim status. 
Administrators manage item reports and review ownership claims.

## 2. Development Environment

- IDE: NetBeans
- Programming Language: Java
- JDK: 21
- Build Tool: Maven
- Database: SQLite
- JDBC Driver: SQLite 
- JDBC 3.46.1.0
- Package Name: lostandfound

## 3. Running the Project

1. Extract the project ZIP file.
2. Open the project in NetBeans.
3. Allow Maven to download the required dependencies.
4. Ensure database.sql and lostandfound.db are located in the project root directory.
5. Run the project using F6.

## 4. Shared Classes

|          Class           |        Responsibility       |
|-------------------------|-----------------------------|
| CampusLostAndFound.java | Main application entry point |
| DatabaseConnection.java | Establishes database connections |
| DatabaseInitializer.java | Initializes the database schema |
| PasswordUtils.java | Hashes and verifies passwords |
| SampleData.java | Inserts sample testing data |
| DatabaseTest.java | Tests database records and constraints |

## 5. Database Schema

Database File: lostandfound.db

### students

- student_id: INTEGER, Primary Key
- name: TEXT
- email: TEXT, Unique
- password_hash: TEXT
- role: TEXT

### item_categories

- category_id: INTEGER, Primary Key
- category_name: TEXT, Unique

### items

- item_id: INTEGER, Primary Key
- student_id: INTEGER, Foreign Key
- category_id: INTEGER, Foreign Key
- item_name: TEXT
- description: TEXT
- private_details: TEXT
- location: TEXT
- report_date: TEXT
- report_type: TEXT
- status: TEXT

### claims

- claim_id: INTEGER, Primary Key
- student_id: INTEGER, Foreign Key
- item_id: INTEGER, Foreign Key
- claim_details: TEXT
- claim_date: TEXT
- status: TEXT

## 6. Standard Values

|      Field  | Allowed Values |
|------------|-----------------|
| User Role | Student, Admin |
| Report Type | Lost, Found |
| Item Status | Open, Returned |
| Claim Status | Pending, Approved, Rejected |
| Date Format | YYYY-MM-DD |

## 7. Sample Accounts

| Name | Email | Password | Role |
|---|---|---|---|
| Sara | sara@example.com | Student123 | Student |
| Nora | nora@example.com | Student123 | Student |
| Admin | admin@example.com | Admin123 | Admin |

These accounts are for testing purposes only.

## 8. Database Connection

All team members must use the shared DatabaseConnection class.

*java*
Connection conn = DatabaseConnection.getConnection();


Use PreparedStatement for SQL queries containing user input. Close database connections and statements after use.

## 9. Business Rules

- Claims must be submitted for found items only.
- Claims cannot be submitted for returned items.
- Duplicate pending claims by the same student for the same item are prohibited.
- An item can only be marked as Returned after its claim has been approved.
- Private item details and personal contact information must not be publicly displayed.
- Students must not access administrator functions.
- Required fields and dates must be validated.
- Database errors must be handled appropriately.

## 10. Team Responsibilities

### Student 1

- Database design and connection
- Login and registration
- Authentication and role-based navigation

### Student 2

- Lost and found item reporting
- Item management
- Add, update, and delete operations

### Student 3

- Student dashboard
- Search and filter items
- Display item details

### Student 4

- Submit ownership claims
- View personal claim status
- Validate claim eligibility

### Student 5

- Administrator dashboard
- Review claims
- Approve and reject claims
- Update item return status
- Final application integration

## 11. Database Testing Results

| Test | Result |
|---|---|
| Student Records | PASS - 3 records |
| Category Records | PASS - 7 records |
| Item Records | PASS - 5 records |
| Claim Records | PASS - 3 records |
| Foreign Key Constraint | PASS |
| Duplicate Pending Claim | PASS |
| Password Verification | PASS |

## 12. Team Development Guidelines

- Use the lostandfound package for all Java classes.
- Do not change database table or column names without team agreement.
- Do not modify shared classes without notifying the team.
- Use Java Swing for graphical interfaces.
- Implement event handling and exception handling.
- Work on a separate local copy of the project.
- Test each module before final integration.
- Document implemented interfaces and testing results.
- Do not automatically reinsert sample accounts, items, or claims during normal application startup.

## 13. Current Project Status

Completed:

- Project setup
- Maven configuration
- Database schema
- JDBC connection
- Database initialization
- Password hashing
- Sample data
- Initial database testing

Pending:

- Graphical user interfaces
- Login and registration
- Item reporting and management
- Search and filtering
- Claim submission and review
- Remaining business rule enforcement
- Final application integration
- Complete system testing
- Project report
