package analysis.application.dto;

public record SourceFile(String studentId, String assignmentId,
                         String originalName, byte[] content) {
}
