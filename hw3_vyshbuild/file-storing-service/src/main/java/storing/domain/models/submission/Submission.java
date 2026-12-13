package storing.domain.models.submission;

import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;

import java.time.Instant;
import java.util.Objects;

public final class Submission {

    private final SubmissionId id;
    private final StudentId studentId;
    private final AssignmentId assignmentId;
    private final Instant submittedAt;
    private final Artifact artifact;

    private Submission(SubmissionId id,
                       StudentId studentId,
                       AssignmentId assignmentId,
                       Instant submittedAt,
                       Artifact artifact) {

        this.id = Objects.requireNonNull(id);
        this.studentId = Objects.requireNonNull(studentId);
        this.assignmentId = Objects.requireNonNull(assignmentId);
        this.submittedAt = Objects.requireNonNull(submittedAt);
        this.artifact = Objects.requireNonNull(artifact);
    }

    public static Submission create(
            StudentId studentId,
            AssignmentId assignmentId,
            String originalName,
            long size,
            String contentType) {

        Artifact artifact = new Artifact(
                ArtifactId.generate(),
                originalName,
                size,
                contentType
        );

        return new Submission(
                SubmissionId.generate(),
                studentId,
                assignmentId,
                Instant.now(),
                artifact
        );
    }

    public static Submission restore(
            SubmissionId id,
            StudentId studentId,
            AssignmentId assignmentId,
            Instant submittedAt,
            ArtifactView artifactView) {

        Artifact artifact = new Artifact(
                artifactView.id(),
                artifactView.originalName(),
                artifactView.size(),
                artifactView.contentType()
        );

        return new Submission(
                id,
                studentId,
                assignmentId,
                submittedAt,
                artifact
        );
    }

    public SubmissionId getId() {
        return id;
    }

    public StudentId getStudentId() {
        return studentId;
    }

    public AssignmentId getAssignmentId() {
        return assignmentId;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public ArtifactView getArtifact() {
        return artifact.toView();
    }
}
