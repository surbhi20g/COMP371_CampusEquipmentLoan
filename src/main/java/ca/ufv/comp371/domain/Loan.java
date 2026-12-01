package ca.ufv.comp371.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public record Loan(
        String loanId,
        String studentId,
        String equipmentId,
        int requestedDays,
        LoanStatus status,
        Instant requestedAt,
        Instant checkoutAt,
        Instant dueAt,
        Instant returnedAt) {

    public Loan {
        if (loanId == null || loanId.isBlank()
                || studentId == null || studentId.isBlank()
                || equipmentId == null || equipmentId.isBlank()
                || requestedDays < 1 || status == null
                || requestedAt == null) {
            throw new IllegalArgumentException("Invalid loan details.");
        }
    }

    public static Loan request(
            String studentId, String equipmentId,
            int days, Instant now) {

        return new Loan(UUID.randomUUID().toString(),
                new Student(studentId).studentId(),
                equipmentId, days, LoanStatus.PENDING,
                now, null, null, null);
    }

    public Loan approve() {
        requireStatus(LoanStatus.PENDING);
        return copy(LoanStatus.APPROVED, checkoutAt, dueAt, returnedAt);
    }

    public Loan reject() {
        requireStatus(LoanStatus.PENDING);
        return copy(LoanStatus.REJECTED, checkoutAt, dueAt, returnedAt);
    }

    public Loan checkOut(Instant now) {
        requireStatus(LoanStatus.APPROVED);
        if (now == null) {
            throw new IllegalArgumentException("Checkout time is required.");
        }
        return copy(LoanStatus.CHECKED_OUT, now,
                now.plus(requestedDays, ChronoUnit.DAYS), null);
    }

    public Loan returnEquipment(Instant now) {
        requireStatus(LoanStatus.CHECKED_OUT);
        if (now == null || now.isBefore(checkoutAt)) {
            throw new IllegalArgumentException("Invalid return time.");
        }
        return copy(LoanStatus.RETURNED, checkoutAt, dueAt, now);
    }

    private void requireStatus(LoanStatus expected) {
        if (status != expected) {
            throw new IllegalStateException(
                    "Operation requires status " + expected);
        }
    }

    private Loan copy(LoanStatus newStatus, Instant checkedOut,
                      Instant due, Instant returned) {
        return new Loan(loanId, studentId, equipmentId,
                requestedDays, newStatus, requestedAt,
                checkedOut, due, returned);
    }
}
