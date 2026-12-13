package storing.domain.models.submission;

import java.util.Objects;

final class Artifact {

    private final ArtifactId id;
    private final String originalName;
    private final long size;
    private final String contentType;

    Artifact(ArtifactId id, String originalName,
             long size, String contentType) {

        this.id = Objects.requireNonNull(id, "Artifact ID cannot be null");

        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException("File name cannot be empty");
        }

        if (size < 0) {
            throw new IllegalArgumentException("File size cannot be negative");
        }

        this.originalName = originalName;
        this.size = size;
        this.contentType = contentType;
    }

    ArtifactView toView() {
        return new ArtifactView(id, originalName, size, contentType);
    }
}
