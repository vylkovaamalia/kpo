package storing.application.services;

import storing.application.dto.ArtifactDto;
import storing.application.exceptions.ArtifactNotFoundException;
import storing.application.port.FileStorage;
import storing.domain.models.submission.ArtifactId;
import storing.domain.models.submission.ArtifactView;
import storing.domain.models.submission.Submission;
import storing.domain.repositories.SubmissionRepository;

import java.util.UUID;

public class GetArtifactService {

    private final SubmissionRepository repository;
    private final FileStorage fileStorage;

    public GetArtifactService(SubmissionRepository repository,
                              FileStorage fileStorage) {
        this.repository = repository;
        this.fileStorage = fileStorage;
    }

    public ArtifactDto execute(UUID id) {
        ArtifactId artifactId = new ArtifactId(id);

        Submission submission = repository.findByArtifactId(artifactId)
                .orElseThrow(() -> new ArtifactNotFoundException(id));

        ArtifactView artifact = submission.getArtifact();
        byte[] content = fileStorage.load(artifactId);

        return new ArtifactDto(
                artifact.originalName(),
                artifact.contentType(),
                content
        );
    }
}
