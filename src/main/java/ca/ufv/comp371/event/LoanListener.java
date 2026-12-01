package ca.ufv.comp371.event;

import ca.ufv.comp371.domain.Loan;

// Observer pattern: subscribers receive successful loan updates.
@FunctionalInterface
public interface LoanListener {
    void loanUpdated(Loan loan);
}
