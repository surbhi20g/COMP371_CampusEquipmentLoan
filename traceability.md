# Feature Traceability

| Feature | Requirement / Use Case | UML Artifact | Implementation | Automated Test |
|---|---|---|---|---|
| Request loan | FR-01, UC-01 | Domain Model, Sequence Diagram | LoanService.requestLoan(), Loan.request(), LoanDurationPolicy | validRequestCreatesPendingLoan(), invalidDurationIsRejected() |
| Approve/reject request | FR-02, UC-02 | Loan State Diagram, Design Class Diagram | LoanService.approveLoan(), rejectLoan(), LoanRepository | preventsDoubleApprovalForSameEquipment() |
| Check out equipment | FR-03 | Loan State Diagram, Design Class Diagram | LoanService.checkOutLoan(), Loan.checkOut() | enforcesCheckoutAndReturnStates() |
| Return equipment | FR-04 | Loan State Diagram, Design Class Diagram | LoanService.returnLoan(), Loan.returnEquipment() | enforcesCheckoutAndReturnStates() |

## Requirement-to-Code-to-Test Example

FR-02 requires the system to prevent approval of equipment that already has an approved or checked-out loan.

The Loan State Diagram permits PENDING to APPROVED when equipment is available.

LoanService.approveLoan() queries LoanRepository.findByEquipmentId() and checks for conflicting APPROVED or CHECKED_OUT loans.

The JUnit test preventsDoubleApprovalForSameEquipment() verifies that a second approval fails and the second loan remains PENDING.

This demonstrates traceability from requirement to UML design, implementation, and automated test.
