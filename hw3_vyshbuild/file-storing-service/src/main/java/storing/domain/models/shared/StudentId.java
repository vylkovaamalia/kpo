package storing.domain.models.shared;

public record StudentId(String value) {

    public StudentId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Student ID cannot be empty"
            );
        }
    }
}
