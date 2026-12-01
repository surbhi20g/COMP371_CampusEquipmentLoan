package ca.ufv.comp371.policy;

public final class ShortTermDurationPolicy implements LoanDurationPolicy {
    @Override
    public void validate(int days) {
        if (days < 1 || days > 3) {
            throw new IllegalArgumentException(
                    "Camera and projector loans must be between 1 and 3 days.");
        }
    }
}
