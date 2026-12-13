package gateway.application.dto;

public record SubmissionCommand(
        String studentId,
        String assignmentId,
        String originalName,
        String contentType,
        byte[] content
) {}
