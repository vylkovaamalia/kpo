package gateway.application.dto;

public record ArtifactDto(
        String originalName,
        byte[] content
) {}
