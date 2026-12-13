package storing.domain.models.submission;

public record ArtifactView(
        ArtifactId id,
        String originalName,
        long size,
        String contentType
) {
}
