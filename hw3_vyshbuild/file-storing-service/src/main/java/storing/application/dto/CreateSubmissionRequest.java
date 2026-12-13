package storing.application.dto;

public record CreateSubmissionRequest(
        String studentId,
        String assignmentId,
        String originalName,
        String contentType,
        byte[] content
) {
    public CreateSubmissionRequest {
        if (content == null) {
            throw new IllegalArgumentException("File content cannot be null");
        }
    }
}
