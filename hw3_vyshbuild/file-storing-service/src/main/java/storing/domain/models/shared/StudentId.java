package storing.domain.models.shared;

public record StudentId(String value) {

    public StudentId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Student ID cannot be empty"
            );
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException(
                    "ID cannot exceed 100 characters"
            );
        }
    }
}
