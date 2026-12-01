---
title: "Campus Equipment Loan Management System"
subtitle: "COMP 371 – Object-Oriented Modelling and Design"
date: "December 2026"
---

# 1. Introduction

## 1.1 Project Overview

The Campus Equipment Loan Management System is a Java-based console application designed to manage the borrowing of university equipment such as laptops, cameras, and projectors.

Students can request equipment, while campus staff can approve or reject requests, check out approved equipment, and record returns.

The application uses MongoDB for persistent storage and demonstrates object-oriented design, UML modelling, Repository, Strategy, and Observer design patterns, and automated JUnit testing.

## 1.2 Project Objectives

The objectives are to:

- Manage equipment loan requests and their lifecycle.
- Enforce equipment availability and borrowing-duration rules.
- Prevent conflicting equipment approvals.
- Maintain equipment and loan records using MongoDB.
- Apply appropriate object-oriented architecture and design patterns.
- Verify important application behaviours through automated testing.

## 1.3 Project Scope

This individual project implements four meaningful workflows:

1. Request equipment loan.
2. Approve or reject loan request.
3. Check out approved equipment.
4. Return checked-out equipment.

Supporting operations include registering equipment, viewing equipment, and viewing saved loan records.

The application uses a console interface. Authentication, payment processing, late-return fines, and repair management are outside the project scope.

# 2. Functional Requirements and Use Cases

## 2.1 Functional Requirements

### FR-01: Request Equipment Loan

The system shall allow a student to request equipment by entering a student ID, equipment ID, and requested duration.

The system shall verify that the equipment exists and that the requested duration satisfies the relevant equipment-category policy.

A successful request shall receive a unique loan ID and be stored with PENDING status.

### FR-02: Approve or Reject Loan

The system shall allow campus staff to approve or reject a pending loan request.

Approval shall only be permitted when the equipment has no other APPROVED or CHECKED_OUT loan.

The system shall update the request status to APPROVED or REJECTED after a successful decision.

### FR-03: Check Out Equipment

The system shall allow staff to check out equipment associated with an APPROVED loan.

The system shall record the checkout timestamp, calculate the due date using the requested duration, and update the status to CHECKED_OUT.

### FR-04: Return Equipment

The system shall allow staff to record the return of equipment associated with a CHECKED_OUT loan.

The system shall record the return timestamp and update the status to RETURNED.

## 2.2 Business Rules

| ID | Business Rule |
|---|---|
| BR-01 | Equipment IDs and generated loan IDs must be unique. |
| BR-02 | A request must reference registered equipment. |
| BR-03 | Student IDs cannot be null, empty, or blank. |
| BR-04 | Laptop borrowing duration must be between 1 and 7 days. |
| BR-05 | Camera and projector borrowing duration must be between 1 and 3 days. |
| BR-06 | Only PENDING requests may be approved or rejected. |
| BR-07 | Equipment cannot have more than one APPROVED or CHECKED_OUT loan at a time. |
| BR-08 | Only APPROVED loans may be checked out. |
| BR-09 | Only CHECKED_OUT loans may be returned. |
| BR-10 | The return timestamp cannot precede the checkout timestamp. |

The equipment-duration limits are demonstration rules defined for this project, not official university policies.

## 2.3 Use Case UC-01: Request Equipment Loan

**Primary actor:** Student

**Goal:** Submit a valid equipment borrowing request.

**Trigger:** The student selects Request Equipment Loan.

**Preconditions:**

- The requested equipment is registered in the system.
- The student provides an identifier.

**Main Success Scenario:**

1. The student selects the Request Equipment Loan option.
2. The system prompts for student ID, equipment ID, and requested duration.
3. The student enters the information.
4. The system validates the student ID.
5. The system retrieves the equipment using its ID.
6. The system identifies the equipment category.
7. The applicable LoanDurationPolicy validates the requested duration.
8. The system generates a unique loan ID.
9. The system creates a Loan object with PENDING status and a request timestamp.
10. The LoanRepository saves the request.
11. Registered loan listeners are notified after successful persistence.
12. The system displays the generated loan ID and PENDING status.

**Alternative and Exception Flows:**

- A1: A blank student ID is rejected.
- A2: An unknown equipment ID results in an error.
- A3: A duration outside the category limit is rejected.
- A4: A database failure prevents the system from confirming successful persistence.

**Postcondition:**

A valid PENDING loan request is stored in MongoDB.

## 2.4 Use Case UC-02: Approve or Reject Loan

**Primary actor:** Campus Staff

**Goal:** Review a pending request and approve or reject it.

**Trigger:** Staff selects Approve Loan or Reject Loan.

**Preconditions:**

- The loan exists.
- The loan is currently PENDING.

**Main Success Scenario – Approval:**

1. Staff selects Approve Loan.
2. The system requests a loan ID.
3. Staff enters the loan ID.
4. The system retrieves the loan.
5. The system verifies that its status is PENDING.
6. The system retrieves loans associated with the same equipment.
7. The system checks for existing APPROVED or CHECKED_OUT loans.
8. If equipment is available, the loan transitions to APPROVED.
9. The repository persists the updated record.
10. Registered listeners receive the update.
11. The system displays the APPROVED status.

**Alternative and Exception Flows:**

- A1: An unknown loan ID produces an error.
- A2: A non-PENDING loan cannot be approved or rejected.
- A3: If equipment is unavailable, approval is blocked and the request remains PENDING.
- A4: If staff selects Reject Loan for a pending request, the system changes the status to REJECTED and saves the result.
- A5: A persistence failure prevents the system from confirming a successful update.

**Postconditions:**

The loan becomes APPROVED or REJECTED after a successful operation. A rejected operation does not intentionally modify its status.

# 3. UML Modelling

## 3.1 Domain Model

The domain model represents the primary real-world concepts: Student, Equipment, and Loan.

One student may request multiple loans, and one equipment item may be associated with multiple loans over time.

The application uses student IDs in loan records rather than maintaining a separate student database.

![Figure 1: Domain Model](out/diagrams/domain-model/domain-model.png){width=85%}

## 3.2 Design Class Diagram

The design class diagram represents the important implementation classes, interfaces, responsibilities, and dependencies.

It identifies the domain records, service layer, repository interfaces and implementations, lending strategies, observer interface, and console user interface.

![Figure 2: Design Class Diagram](out/diagrams/design-class-diagram/design-class-diagram.png){width=100%}

## 3.3 Sequence Diagram

The sequence diagram represents UC-01, showing how an equipment request passes through ConsoleMenu, LoanService, repository abstractions, the lending policy, and the loan notification mechanism.

![Figure 3: Request Equipment Loan Sequence Diagram](out/diagrams/loan-sequence-diagram/loan-sequence-diagram.png){width=100%}

## 3.4 Loan State Diagram

The state model shows the permitted loan lifecycle.

PENDING requests can become APPROVED or REJECTED. Approved loans may be checked out, and checked-out loans may be returned.

Invalid state transitions are rejected.

![Figure 4: Loan State Diagram](out/diagrams/loan-state-diagram/loan-state-diagram.png){width=85%}

## 3.5 Architecture Diagram

The system uses a layered architecture separating presentation, application services, domain logic, persistence abstractions, and MongoDB implementations.

![Figure 5: Architecture Diagram](out/diagrams/architecture-diagram/architecture-diagram.png){width=100%}

# 4. Object-Oriented Design and Architecture

## 4.1 Responsibility Assignment

The application separates responsibilities into the following packages:

**domain:** Represents equipment, students, loan records, equipment categories, and loan states.

**service:** LoanService coordinates registration, requests, approval, rejection, checkout, and returns.

**repository:** Defines EquipmentRepository and LoanRepository and provides MongoDB implementations.

**policy:** Defines category-specific loan-duration validation.

**event:** Defines the LoanListener notification interface.

**ui:** ConsoleMenu handles terminal input, menu display, and user interaction.

**Main:** Constructs and connects the application's dependencies.

## 4.2 Object-Oriented Principles

**Single Responsibility Principle:** Domain validation, loan workflows, persistence, and user interaction are handled by different components.

**Open/Closed Principle:** Additional lending policies can be introduced through LoanDurationPolicy implementations without rewriting the core loan workflow.

**Dependency Inversion Principle:** LoanService depends on repository and policy abstractions rather than directly on MongoDB classes.

**Low Coupling:** The service layer does not require MongoDB-specific operations.

**High Cohesion:** Each class has a focused set of responsibilities related to its purpose.

**Information Expert:** Loan manages its own valid lifecycle transitions, while Equipment validates equipment information.

**Controller:** LoanService coordinates the system operations requested through ConsoleMenu.

# 5. Design Patterns

## 5.1 Repository Pattern

**Problem:** Direct database operations inside the service layer would create unnecessary coupling and make unit testing harder.

**Implementation:**

- EquipmentRepository
- LoanRepository
- MongoEquipmentRepository
- MongoLoanRepository

**Benefit:** The service layer works with persistence abstractions. Different implementations can be supplied without rewriting business logic.

The MongoDB implementations translate Java objects into BSON documents and retrieve them from their respective collections.

## 5.2 Strategy Pattern

**Problem:** Different equipment categories require different borrowing-duration rules.

**Implementation:**

- LoanDurationPolicy
- LaptopDurationPolicy
- ShortTermDurationPolicy

**Behaviour:**

LaptopDurationPolicy allows 1–7 days.

ShortTermDurationPolicy allows 1–3 days for cameras and projectors.

**Benefit:** Category-specific lending rules remain separate from the core LoanService workflow.

## 5.3 Observer Pattern

**Problem:** Loan updates may need to be reported without making the service depend directly on specific notification implementations.

**Implementation:**

- LoanListener
- LoanService.addListener()
- LoanService.saveAndNotify()

**Behaviour:** After a successful repository save, LoanService notifies registered listeners.

**Benefit:** Additional listeners can be registered without placing their responsibilities inside the loan workflow.

Listener failures are isolated from the successful persistence operation.

# 6. MongoDB Persistence

MongoDB stores equipment and loan information using separate collections.

## 6.1 Equipment Collection

Equipment documents contain:

- Equipment ID
- Equipment name
- Equipment category

## 6.2 Loan Collection

Loan documents contain:

- Loan ID
- Student ID
- Equipment ID
- Requested duration
- Loan status
- Request timestamp
- Checkout timestamp
- Due timestamp
- Return timestamp

## 6.3 Persistence Architecture

The application uses the following dependency direction:

ConsoleMenu → LoanService → Repository Interfaces → MongoDB Repository Implementations → MongoDB.

MongoDB implementations use document upserts to save equipment and loan records.

Configuration is supplied through environment variables, with a default local MongoDB connection.

## 6.4 Persistence Verification

Manual integration verification should demonstrate:

1. Registering equipment.
2. Creating and updating a loan.
3. Exiting the application.
4. Restarting the application.
5. Retrieving the previously stored records.

Successful restart verification demonstrates persistence across application runs.

# 7. Automated Testing

JUnit 5 is used to test business logic independently of MongoDB through in-memory repository implementations.

The initial automated test suite contains four tests.

## 7.1 Test Cases

**Test 1: validRequestCreatesPendingLoan()**

Verifies that a valid request creates a PENDING loan and saves it through the repository.

**Test 2: invalidDurationIsRejected()**

Verifies that an invalid camera borrowing duration is rejected and no loan is saved.

**Test 3: preventsDoubleApprovalForSameEquipment()**

Verifies that two requests for the same equipment cannot both be approved sequentially.

**Test 4: enforcesCheckoutAndReturnStates()**

Verifies that checkout before approval and return before checkout are rejected, while valid transitions succeed.

## 7.2 Test Results

The JUnit execution on December 1, 2026 reported:

- Tests run: 4
- Failures: 0
- Errors: 0
- Skipped: 0
- Maven build: SUCCESS

The tests cover distinct meaningful behaviours and include successful and invalid scenarios.

# 8. Design Decision Record

## DDR-01: Console Interface

**Alternatives:** Java console or JavaFX.

**Decision:** Java console.

**Reason:** It supports the required workflows while keeping the focus on domain behaviour, architecture, and testing.

## DDR-02: Repository Abstraction

**Alternatives:** Direct MongoDB access inside services or repository interfaces.

**Decision:** Repository interfaces with separate MongoDB implementations.

**Reason:** Separates database details from application logic and supports independent tests.

## DDR-03: Lending Strategy

**Alternatives:** Category-specific conditional statements or interchangeable lending policies.

**Decision:** Strategy pattern.

**Reason:** Equipment lending rules vary by category and can be implemented separately.

## DDR-04: Loan Update Notification

**Alternatives:** Hard-coded notification output or registered listeners.

**Decision:** Observer pattern.

**Reason:** Separates notification behaviour from the core loan workflow.

## DDR-05: Domain Objects

**Alternatives:** Mutable domain classes or immutable records.

**Decision:** Immutable Java records with explicit state-transition methods.

**Reason:** Reduces unintended state changes and makes lifecycle validation clearer.

## DDR-06: Automated Testing

**Alternatives:** Tests requiring a live MongoDB connection or tests using in-memory repository implementations.

**Decision:** In-memory repositories for unit tests.

**Reason:** Enables predictable testing of business rules without requiring database connectivity.

# 9. Feature Traceability

The following table maps the four major features to requirements, models, implementation classes, and automated verification.

| Feature | Requirement and UML | Implementation and Test |
|---|---|---|
| Request loan | FR-01, UC-01; Domain Model, Sequence Diagram | LoanService.requestLoan(), Loan.request(), LoanDurationPolicy; validRequestCreatesPendingLoan(), invalidDurationIsRejected() |
| Approve or reject | FR-02, UC-02; State Diagram, Design Class Diagram | LoanService.approveLoan(), rejectLoan(), LoanRepository; preventsDoubleApprovalForSameEquipment() verifies conflicting approval |
| Check out | FR-03; State Diagram, Design Class Diagram | LoanService.checkOutLoan(), Loan.checkOut(); enforcesCheckoutAndReturnStates() |
| Return | FR-04; State Diagram, Design Class Diagram | LoanService.returnLoan(), Loan.returnEquipment(); enforcesCheckoutAndReturnStates() |

## 9.1 Detailed Requirement-to-Code-to-Test Trace

**Requirement:** FR-02 requires the system to prevent conflicting approvals for the same equipment.

**UML representation:** The Loan State Diagram permits the PENDING-to-APPROVED transition when equipment is available.

**Implementation:** LoanService.approveLoan() uses LoanRepository.findByEquipmentId() to identify loans already APPROVED or CHECKED_OUT.

**Test:** preventsDoubleApprovalForSameEquipment() creates two requests for one equipment item, approves the first, and verifies that approval of the second is rejected while it remains PENDING.

This provides a direct connection between the functional requirement, UML model, Java implementation, and automated verification.

# 10. Limitations

The application is intended as an academic demonstration rather than a production campus lending system.

It does not provide authentication, access control, payment processing, or overdue penalties.

Student identifiers are entered manually. Separate student accounts are not maintained.

The current availability check and approval update are separate operations; simultaneous approvals would require stronger concurrency control in a production system.

# 11. Conclusion

The Campus Equipment Loan Management System demonstrates how functional requirements can be transformed into UML models, object-oriented Java classes, business rules, design patterns, persistent storage, and automated tests.

Its four meaningful workflows provide a manageable individual-project scope while demonstrating responsibility separation, abstraction, state management, and meaningful verification.

