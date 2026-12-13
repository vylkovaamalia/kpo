package storing.domain.repositories;

import storing.domain.models.shared.AssignmentId;
import storing.domain.models.submission.ArtifactId;
import storing.domain.models.submission.Submission;
import storing.domain.models.submission.SubmissionId;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository {

    void save(Submission submission);

    Optional<Submission> findById(SubmissionId id);

    Optional<Submission> findByArtifactId(ArtifactId artifactId);

    List<Submission> findByAssignmentId(AssignmentId assignmentId);
}
