package storing.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import storing.application.dto.SubmissionDto;
import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;
import storing.domain.models.submission.Submission;
import storing.domain.repositories.SubmissionRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAssignmentSubmissionsServiceTest {

    @Mock
    private SubmissionRepository repository;

    private GetAssignmentSubmissionsService service;

    private final AssignmentId assignmentId = new AssignmentId("hw-3");

    @BeforeEach
    void setUp() {
        service = new GetAssignmentSubmissionsService(repository);
    }

    @Test
    void shouldReturnAllAssignmentSubmissions() {
        Submission first = createSubmission("student-1");
        Submission second = createSubmission("student-2");

        when(repository.findByAssignmentId(assignmentId))
                .thenReturn(List.of(first, second));

        List<SubmissionDto> result = service.execute(assignmentId.value());

        assertEquals(2, result.size());
        assertTrue(result.contains(SubmissionDto.from(first)));
        assertTrue(result.contains(SubmissionDto.from(second)));
    }

    @Test
    void shouldReturnEmptyListWhenNoSubmissionsExist() {
        when(repository.findByAssignmentId(assignmentId))
                .thenReturn(List.of());

        List<SubmissionDto> result = service.execute(assignmentId.value());

        assertTrue(result.isEmpty());
    }

    private Submission createSubmission(String studentId) {
        return Submission.create(
                new StudentId(studentId),
                assignmentId,
                "solution.zip",
                1024,
                "application/zip"
        );
    }
}
