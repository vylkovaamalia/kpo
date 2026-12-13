package storing.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import storing.application.dto.SubmissionDto;
import storing.application.exceptions.SubmissionNotFoundException;
import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;
import storing.domain.models.submission.Submission;
import storing.domain.models.submission.SubmissionId;
import storing.domain.repositories.SubmissionRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetSubmissionServiceTest {

    @Mock
    private SubmissionRepository repository;

    private GetSubmissionService service;

    @BeforeEach
    void setUp() {
        service = new GetSubmissionService(repository);
    }

    @Test
    void shouldReturnExistingSubmission() {
        Submission submission = Submission.create(
                new StudentId("student-42"),
                new AssignmentId("hw-3"),
                "solution.zip",
                1024,
                "application/zip"
        );

        when(repository.findById(submission.getId()))
                .thenReturn(Optional.of(submission));

        SubmissionDto result = service.execute(submission.getId().value());

        assertEquals(submission.getId().value(), result.id());
        assertEquals("student-42", result.studentId());
        assertEquals("hw-3", result.assignmentId());
        assertEquals("solution.zip", result.originalName());
        assertEquals(1024, result.size());
        assertEquals("application/zip", result.contentType());
        assertEquals(submission.getSubmittedAt(), result.submittedAt());
        assertEquals(submission.getArtifact().id().value(), result.artifactId());
    }

    @Test
    void shouldThrowExceptionWhenSubmissionNotFound() {
        SubmissionId id = SubmissionId.generate();

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(SubmissionNotFoundException.class,
                () -> service.execute(id.value()));
    }
}
