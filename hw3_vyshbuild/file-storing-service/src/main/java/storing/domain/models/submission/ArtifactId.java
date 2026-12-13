package storing.domain.models.submission;

import java.util.Objects;
import java.util.UUID;

public record ArtifactId(UUID value) {

    public ArtifactId {
        Objects.requireNonNull(value, "Artifact ID cannot be null");
    }

    public static ArtifactId generate() {
        return new ArtifactId(UUID.randomUUID());
    }
}
