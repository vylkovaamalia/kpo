package storing.infrastructure.persistence.mappers;

import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;
import storing.domain.models.submission.ArtifactId;
import storing.domain.models.submission.ArtifactView;
import storing.domain.models.submission.Submission;
import storing.domain.models.submission.SubmissionId;
import storing.infrastructure.persistence.entities.SubmissionEntity;

public final class SubmissionMapper {

    private SubmissionMapper() {
    }

    public static SubmissionEntity toEntity(Submission submission) {
        ArtifactView artifact = submission.getArtifact();

        return new SubmissionEntity(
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

    public static Submission toDomain(SubmissionEntity entity) {
        ArtifactView artifact = new ArtifactView(
                new ArtifactId(entity.getArtifactId()),
                entity.getOriginalName(),
                entity.getFileSize(),
                entity.getContentType()
        );

        return Submission.restore(
                new SubmissionId(entity.getId()),
                new StudentId(entity.getStudentId()),
                new AssignmentId(entity.getAssignmentId()),
                entity.getSubmittedAt(),
                artifact
        );
    }
}
