package storing.domain.models.shared;

public record AssignmentId(String value) {

    public AssignmentId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Assignment ID cannot be empty"
            );
        }
    }
}
