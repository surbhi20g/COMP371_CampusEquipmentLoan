# Campus Equipment Loan Management System

## 1. Project Overview

The Campus Equipment Loan Management System is an individual Java-based application designed to manage the borrowing of university equipment, including laptops, cameras, and projectors. Students can request equipment, while campus staff can approve or reject requests, check out equipment, and record returns.

The system uses MongoDB to persist equipment and loan records. Its design emphasizes object-oriented principles, business-rule validation, and clear separation of responsibilities.

## 2. Functional Requirements

**FR-01: Request Equipment Loan**

The system shall allow a student to request equipment by entering a student ID, an equipment ID, and the number of borrowing days. It shall verify that the equipment exists and that the requested duration satisfies the applicable lending policy. A successful request shall be saved with PENDING status and a unique loan ID.

**FR-02: Approve or Reject Loan Request**

The system shall allow staff to approve or reject a pending loan request. Approval shall be permitted only when no other approved or checked-out loan exists for the requested equipment. A successful decision changes the loan status to APPROVED or REJECTED.

**FR-03: Check Out Equipment**

The system shall allow staff to check out equipment associated with an APPROVED loan. It shall record the checkout timestamp, calculate the due date based on the approved loan duration, and change the loan status to CHECKED_OUT.

**FR-04: Return Equipment**

The system shall allow staff to record the return of equipment associated with a CHECKED_OUT loan. It shall record the return timestamp and change the loan status to RETURNED.

### Supporting Operations

- Register new campus equipment using a unique equipment ID, name, and category.
- View registered equipment.
- View saved loan records and their current statuses.

## 3. Business Rules

| ID | Business Rule |
|---|---|
| BR-01 | Equipment IDs and loan IDs must be unique. |
| BR-02 | A request must reference an existing equipment item. |
| BR-03 | Student IDs cannot be empty or blank. |
| BR-04 | Laptop borrowing is limited to 1–7 days. |
| BR-05 | Camera and projector borrowing is limited to 1–3 days. |
| BR-06 | Only PENDING requests may be approved or rejected. |
| BR-07 | Equipment cannot have more than one APPROVED or CHECKED_OUT loan at a time. |
| BR-08 | Only APPROVED loans can be checked out. |
| BR-09 | Only CHECKED_OUT loans can be returned. |

These lending-duration limits are application-specific demonstration rules, not official university lending policies.

## 4. Fully Described Use Cases

### UC-01: Request Equipment Loan

**Primary Actor:** Student

**Goal:** Submit a valid equipment borrowing request.

**Preconditions:**
- The requested equipment is registered in the system.
- The student has an ID to enter.

**Trigger:** The student selects the Request Equipment Loan option.

**Main Success Scenario:**

1. The student selects the equipment loan request option.
2. The system prompts for the student ID, equipment ID, and requested duration.
3. The student enters the required information.
4. The system validates the student ID.
5. The system retrieves the equipment record using its ID.
6. The system selects the applicable loan-duration policy based on equipment category.
7. The system validates the requested duration.
8. The system creates a loan record with a unique ID, request timestamp, and PENDING status.
9. The system saves the loan through the repository.
10. The system displays the generated loan ID and confirms the pending request.

**Alternative and Exception Flows:**

- **A1 – Invalid student ID:** The system displays a validation error and does not create the request.
- **A2 – Unknown equipment ID:** The system reports that the equipment was not found.
- **A3 – Invalid duration:** The system rejects a request exceeding the permitted category limit or having a duration below one day.
- **A4 – Database failure:** The system reports the failure instead of confirming that the loan was saved.

**Postcondition:** A valid request is persisted in MongoDB with PENDING status.

### UC-02: Approve or Reject Equipment Loan

**Primary Actor:** Campus Staff

**Goal:** Review a pending equipment loan request and make an approval decision.

**Preconditions:**
- The loan request exists in the database.
- The request has PENDING status.

**Trigger:** Staff selects the Approve Loan or Reject Loan option.

**Main Success Scenario – Approval:**

1. Staff selects the Approve Loan option.
2. The system prompts for the loan ID.
3. Staff enters the loan ID.
4. The system retrieves the corresponding loan record.
5. The system verifies that the loan is PENDING.
6. The system retrieves existing loans associated with the same equipment.
7. The system checks that no other loan is APPROVED or CHECKED_OUT.
8. The system changes the request status to APPROVED.
9. The system persists the updated loan record.
10. The system notifies registered listeners and displays the updated status.

**Alternative and Exception Flows:**

- **A1 – Unknown loan ID:** The system displays an error.
- **A2 – Non-pending request:** The system rejects the operation because the current status does not permit approval or rejection.
- **A3 – Equipment unavailable:** The system blocks approval and leaves the request PENDING.
- **A4 – Rejection selected:** Staff enters the pending loan ID using the Reject Loan option. The system changes the status to REJECTED and persists the change without performing an availability check.
- **A5 – Database failure:** The system reports an error instead of confirming the status update.

**Postconditions:**
- Successful approval results in APPROVED status.
- Successful rejection results in REJECTED status.
- An unsuccessful operation does not intentionally change the loan status.

## 5. Scope and Limitations

The system implements four meaningful loan-management workflows. It provides a console-based interface and uses local MongoDB persistence.

Student and staff roles represent the intended users; the demonstration does not implement login authentication or role-based access control. The system does not handle monetary payments, late-return fines, or equipment repair management.

The project focuses on correct business behaviour, object-oriented architecture, design patterns, persistence, and automated testing.