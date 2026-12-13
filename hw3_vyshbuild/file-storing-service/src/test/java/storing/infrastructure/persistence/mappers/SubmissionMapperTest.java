package storing.infrastructure.persistence.mappers;

import org.junit.jupiter.api.Test;
import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;
import storing.domain.models.submission.Submission;
import storing.infrastructure.persistence.entities.SubmissionEntity;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionMapperTest {

    @Test
    void shouldPreserveSubmissionAfterMapping() {
        Submission original = Submission.create(
                new StudentId("student-42"),
                new AssignmentId("hw-3"),
                "solution.zip",
                1024,
                "application/zip"
        );

        SubmissionEntity entity = SubmissionMapper.toEntity(original);
        Submission restored = SubmissionMapper.toDomain(entity);

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getStudentId(), restored.getStudentId());
        assertEquals(original.getAssignmentId(), restored.getAssignmentId());
        assertEquals(original.getSubmittedAt(), restored.getSubmittedAt());
        assertEquals(original.getArtifact(), restored.getArtifact());
    }
}
