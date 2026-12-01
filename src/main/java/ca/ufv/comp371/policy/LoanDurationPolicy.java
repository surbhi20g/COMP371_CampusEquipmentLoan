package ca.ufv.comp371.policy;

// Strategy pattern: different equipment types have different lending rules.
public interface LoanDurationPolicy {
    void validate(int days);
}
