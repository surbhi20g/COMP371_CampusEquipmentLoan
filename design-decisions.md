# Design Decision Record

## DDR-01: User Interface
Alternatives: Java console and JavaFX.
Decision: Java console.
Reason: The console supports all required workflows while keeping the implementation focused on object-oriented design and correctness.

## DDR-02: Database and Repository
Alternatives: Direct MongoDB access from services or repository interfaces.
Decision: Separate EquipmentRepository and LoanRepository interfaces, with MongoDB implementations.
Reason: Business logic remains independent of database-specific code, improving maintainability and testability.

## DDR-03: Strategy Pattern
Alternatives: Conditional statements or separate lending-policy implementations.
Decision: LoanDurationPolicy with LaptopDurationPolicy and ShortTermDurationPolicy.
Reason: Equipment categories require different loan-duration rules. Strategy isolates these variations.

## DDR-04: Observer Pattern
Alternatives: Direct notifications in every workflow or registered listeners.
Decision: LoanListener notified after successful persistence.
Reason: Loan status notifications can be extended without modifying the core workflow logic.

## DDR-05: Immutable Domain Objects
Alternatives: Mutable Loan objects or immutable Java records.
Decision: Immutable records with methods for valid status changes.
Reason: State transitions are explicit and invalid operations are rejected.

## DDR-06: Automated Testing
Alternatives: Database-dependent tests or in-memory repository implementations.
Decision: Use JUnit with in-memory repositories for service tests.
Reason: Business rules can be verified independently of MongoDB availability.
