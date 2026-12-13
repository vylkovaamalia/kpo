package storing.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import storing.infrastructure.persistence.entities.SubmissionEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataSubmissionRepository
        extends JpaRepository<SubmissionEntity, UUID> {

    Optional<SubmissionEntity> findByArtifactId(UUID artifactId);

    List<SubmissionEntity> findByAssignmentId(String assignmentId);
}
