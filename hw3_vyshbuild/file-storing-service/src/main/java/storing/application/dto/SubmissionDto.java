package storing.application.dto;

import storing.domain.models.submission.ArtifactView;
import storing.domain.models.submission.Submission;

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
) {

    public static SubmissionDto from(Submission submission) {
        ArtifactView artifact = submission.getArtifact();

        return new SubmissionDto(
                submission.getId().value(),
                submission.getStudentId().value(),
                submission.getAssignmentId().value(),
                submission.getSubmittedAt(),
                artifact.id().value(),
                artifact.originalName(),
                artifact.size(),
                artifact.contentType()
        );
    }
}
