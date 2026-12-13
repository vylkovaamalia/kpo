package storing.application.services;

import storing.application.dto.CreateSubmissionRequest;
import storing.application.dto.SubmissionDto;
import storing.application.port.FileStorage;
import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;
import storing.domain.models.submission.ArtifactId;
import storing.domain.models.submission.Submission;
import storing.domain.repositories.SubmissionNotSavedException;
import storing.domain.repositories.SubmissionRepository;

public class CreateSubmissionService {

    private final SubmissionRepository repository;
    private final FileStorage fileStorage;

    public CreateSubmissionService(SubmissionRepository repository,
                                   FileStorage fileStorage) {
        this.repository = repository;
        this.fileStorage = fileStorage;
    }

    public SubmissionDto execute(CreateSubmissionRequest request) {
        Submission submission = createSubmission(request);
        ArtifactId artifactId = submission.getArtifact().id();

        fileStorage.save(artifactId, request.content());

        try {
            repository.save(submission);
        } catch (SubmissionNotSavedException exception) {
            rollbackFile(artifactId, exception);
            throw exception;
        }

        return SubmissionDto.from(submission);
    }

    private Submission createSubmission(CreateSubmissionRequest request) {
        return Submission.create(
                new StudentId(request.studentId()),
                new AssignmentId(request.assignmentId()),
                request.originalName(),
                request.content().length,
                request.contentType()
        );
    }

    private void rollbackFile(ArtifactId id, RuntimeException original) {
        try {
            fileStorage.delete(id);
        } catch (RuntimeException exception) {
            original.addSuppressed(exception);
        }
    }
}
