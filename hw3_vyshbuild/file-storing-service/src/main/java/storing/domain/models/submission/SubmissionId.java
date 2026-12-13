package storing.domain.models.submission;

import java.util.Objects;
import java.util.UUID;

public record SubmissionId(UUID value) {

    public SubmissionId {
        Objects.requireNonNull(value, "Submission ID cannot be null");
    }

    public static SubmissionId generate() {
        return new SubmissionId(UUID.randomUUID());
    }
}
