package storing.domain.models.submission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionTest {

    private final StudentId studentId = new StudentId("student-42");
    private final AssignmentId assignmentId = new AssignmentId("hw-3");

    private final String fileName = "solution.zip";
    private final String contentType = "application/zip";
    private final long fileSize = 1024;

    @Test
    void shouldCreateSubmission() {
        Submission submission = Submission.create(
                studentId, assignmentId, fileName, fileSize, contentType
        );

        assertNotNull(submission.getId());
        assertNotNull(submission.getSubmittedAt());
        assertEquals(studentId, submission.getStudentId());
        assertEquals(assignmentId, submission.getAssignmentId());
    }

    @Test
    void shouldCreateArtifactWithCorrectMetadata() {
        Submission submission = Submission.create(
                studentId, assignmentId, fileName, fileSize, contentType
        );

        ArtifactView artifact = submission.getArtifact();

        assertNotNull(artifact.id());
        assertEquals(fileName, artifact.originalName());
        assertEquals(fileSize, artifact.size());
        assertEquals(contentType, artifact.contentType());
    }

    @Test
    void shouldRejectNullStudentId() {
        assertThrows(NullPointerException.class,
                () -> Submission.create(
                        null, assignmentId, fileName, fileSize, contentType
                ));
    }

    @Test
    void shouldRejectNullAssignmentId() {
        assertThrows(NullPointerException.class,
                () -> Submission.create(
                        studentId, null, fileName, fileSize, contentType
                ));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldRejectInvalidFileName(String name) {
        assertThrows(IllegalArgumentException.class,
                () -> Submission.create(
                        studentId, assignmentId, name, fileSize, contentType
                ));
    }

    @Test
    void shouldRejectNegativeFileSize() {
        assertThrows(IllegalArgumentException.class,
                () -> Submission.create(
                        studentId, assignmentId, fileName, -1, contentType
                ));
    }

    @Test
    void shouldAllowEmptyFile() {
        Submission submission = Submission.create(
                studentId, assignmentId, fileName, 0, contentType
        );

        assertEquals(0, submission.getArtifact().size());
    }

    @Test
    void shouldAllowMissingContentType() {
        Submission submission = Submission.create(
                studentId, assignmentId, fileName, fileSize, null
        );

        assertNull(submission.getArtifact().contentType());
    }

    @Test
    void shouldRestoreSubmissionWithoutChangingData() {
        SubmissionId id = SubmissionId.generate();
        ArtifactId artifactId = ArtifactId.generate();
        Instant submittedAt = Instant.parse("2026-12-01T10:00:00Z");

        ArtifactView artifact = new ArtifactView(
                artifactId, fileName, fileSize, contentType
        );

        Submission submission = Submission.restore(
                id, studentId, assignmentId, submittedAt, artifact
        );

        assertEquals(id, submission.getId());
        assertEquals(studentId, submission.getStudentId());
        assertEquals(assignmentId, submission.getAssignmentId());
        assertEquals(submittedAt, submission.getSubmittedAt());
        assertEquals(artifact, submission.getArtifact());
    }
}
