package ca.ufv.comp371.domain;

public record Student(String studentId) {
    public Student {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
    }
}
