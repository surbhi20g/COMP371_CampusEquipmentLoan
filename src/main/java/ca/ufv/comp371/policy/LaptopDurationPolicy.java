package ca.ufv.comp371.policy;

public final class LaptopDurationPolicy implements LoanDurationPolicy {
    @Override
    public void validate(int days) {
        if (days < 1 || days > 7) {
            throw new IllegalArgumentException(
                    "Laptop loans must be between 1 and 7 days.");
        }
    }
}
