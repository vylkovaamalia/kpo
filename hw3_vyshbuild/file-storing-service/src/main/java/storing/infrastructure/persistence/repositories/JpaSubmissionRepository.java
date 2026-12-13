package storing.infrastructure.persistence.repositories;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import storing.domain.models.shared.AssignmentId;
import storing.domain.models.submission.ArtifactId;
import storing.domain.models.submission.Submission;
import storing.domain.models.submission.SubmissionId;
import storing.domain.repositories.SubmissionNotSavedException;
import storing.domain.repositories.SubmissionRepository;
import storing.infrastructure.persistence.entities.SubmissionEntity;
import storing.infrastructure.persistence.mappers.SubmissionMapper;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaSubmissionRepository implements SubmissionRepository {

    private final SpringDataSubmissionRepository repository;

    public JpaSubmissionRepository(
            SpringDataSubmissionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(Submission submission) {
        SubmissionEntity entity = SubmissionMapper.toEntity(submission);

        try {
            repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException exception) {
            throw new SubmissionNotSavedException(
                    "Failed to save submission " + entity.getId(),
                    exception
            );
        }
    }

    @Override
    public Optional<Submission> findById(SubmissionId id) {
        return repository.findById(id.value())
                .map(SubmissionMapper::toDomain);
    }

    @Override
    public Optional<Submission> findByArtifactId(ArtifactId artifactId) {
        return repository.findByArtifactId(artifactId.value())
                .map(SubmissionMapper::toDomain);
    }

    @Override
    public List<Submission> findByAssignmentId(AssignmentId assignmentId) {
        return repository.findByAssignmentId(assignmentId.value())
                .stream()
                .map(SubmissionMapper::toDomain)
                .toList();
    }
}
