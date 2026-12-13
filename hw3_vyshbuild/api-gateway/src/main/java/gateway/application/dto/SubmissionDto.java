package gateway.application.dto;

import java.time.Instant;
import java.util.UUID;

public record SubmissionDto(
        UUID id,
        String studentId,
        String assignmentId,
        Instant submittedAt,
        UUID artifactId,
        String originalName,
        long size,
        String contentType
) {}
