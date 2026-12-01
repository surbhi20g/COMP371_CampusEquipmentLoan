# Campus Equipment Loan Management System

COMP 371 – Object-Oriented Modelling and Design
Individual Course Project – Fall 2026

## 1. Project Description

A Java console application for managing university equipment loans.

The system allows students to request laptops, cameras, and projectors. Campus staff can approve or reject requests, check out equipment, and record returns.

## 2. Features

1. Request Equipment Loan
2. Approve or Reject Loan
3. Check Out Equipment
4. Return Equipment

Supporting operations:
- Register equipment
- View equipment
- View loan records

## 3. Technologies

- Java: Eclipse Temurin JDK 21.0.12
- Apache Maven
- MongoDB 8.0
- MongoDB Java synchronous driver 5.6.0
- JUnit 5
- PlantUML
- Git

## 4. Design Patterns

Repository:
EquipmentRepository and LoanRepository separate business logic from MongoDB implementations.

Strategy:
LoanDurationPolicy supports different borrowing rules for laptops, cameras, and projectors.

Observer:
LoanListener receives notifications after successful loan updates.

## 5. Prerequisites

Install:
- JDK 21
- Maven
- MongoDB Community Server 8.0

## 6. Database Configuration

Start MongoDB on macOS:

brew services start mongodb-community@8.0

By default, the application connects to:

mongodb://localhost:27017

Database name:

comp371_equipment_loan

Optional environment variables:

MONGODB_URI
MONGODB_DATABASE

Example:

export MONGODB_URI="mongodb://localhost:27017"
export MONGODB_DATABASE="comp371_equipment_loan"

Never commit credentials or connection strings containing passwords.

## 7. Build Instructions

Open a terminal in the project root.

Select Java 21 on macOS:

export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"

Compile the project:

mvn clean compile

## 8. Run the Application

mvn exec:java -Dexec.mainClass=ca.ufv.comp371.Main

The console displays the available operations.

## 9. Example Workflow

1. Register equipment:
   ID: L001
   Name: Dell Laptop
   Category: LAPTOP

2. Request a loan:
   Student ID: S001
   Equipment ID: L001
   Duration: 3 days

3. Copy the generated loan ID.

4. Approve the loan using its ID.

5. Check out the equipment.

6. Return the equipment.

7. View all loans to confirm the RETURNED status.

## 10. Business Rules

- Laptop loans: 1–7 days.
- Camera/projector loans: 1–3 days.
- Only PENDING loans can be approved or rejected.
- Equipment cannot have conflicting approved or checked-out loans.
- Only APPROVED loans can be checked out.
- Only CHECKED_OUT loans can be returned.

## 11. Automated Testing

Run:

mvn clean test

The JUnit tests cover:

- Valid loan requests
- Invalid borrowing durations
- Conflicting loan approvals
- Checkout and return state transitions

## 12. Persistence Verification

1. Register equipment and create a loan.
2. Complete the loan workflow.
3. Exit the application.
4. Restart the application.
5. Select View All Loans.
6. Verify that the saved record remains available.

## 13. Project Documentation

See documentation.pdf for:

- Functional requirements
- Two fully described use cases
- UML diagrams
- Object-oriented architecture
- Design patterns
- MongoDB persistence
- Design decision record
- Feature traceability
- Testing evidence

Editable PlantUML diagrams are located in diagrams/.

## 14. Git Repository

TODO: https://github.com/surbhi20g/COMP371_CampusEquipmentLoan.git

## 15. Technical Demonstration

TODO: Add accessible demonstration video URL before submission.

The demonstration covers application features, MongoDB persistence, automated tests, architecture, patterns, and traceability.

## 16. Scope Limitations

The application is a classroom demonstration.

It does not implement authentication, payment processing, late fines, or role-based access control.

Student and staff operations are simulated through the console menu.
