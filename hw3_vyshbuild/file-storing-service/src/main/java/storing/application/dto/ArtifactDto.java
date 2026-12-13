package storing.application.dto;

public record ArtifactDto(
        String originalName,
        String contentType,
        byte[] content
) {
}
