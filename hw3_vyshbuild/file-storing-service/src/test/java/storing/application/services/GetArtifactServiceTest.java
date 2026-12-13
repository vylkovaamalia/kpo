package storing.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import storing.application.dto.ArtifactDto;
import storing.application.exceptions.ArtifactNotFoundException;
import storing.application.port.FileStorage;
import storing.domain.models.shared.AssignmentId;
import storing.domain.models.shared.StudentId;
import storing.domain.models.submission.ArtifactId;
import storing.domain.models.submission.Submission;
import storing.domain.repositories.SubmissionRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetArtifactServiceTest {

    @Mock
    private SubmissionRepository repository;

    @Mock
    private FileStorage fileStorage;

    private GetArtifactService service;

    private Submission submission;
    private ArtifactId artifactId;

    private final byte[] content = {1, 2, 3, 4};

    @BeforeEach
    void setUp() {
        service = new GetArtifactService(repository, fileStorage);

        submission = Submission.create(
                new StudentId("student-42"),
                new AssignmentId("hw-3"),
                "solution.zip",
                content.length,
                "application/zip"
        );

        artifactId = submission.getArtifact().id();
    }

    @Test
    void shouldReturnArtifactWithContent() {
        when(repository.findByArtifactId(artifactId))
                .thenReturn(Optional.of(submission));

        when(fileStorage.load(artifactId))
                .thenReturn(content);

        ArtifactDto result = service.execute(artifactId.value());

        assertEquals("solution.zip", result.originalName());
        assertEquals("application/zip", result.contentType());
        assertArrayEquals(content, result.content());
    }

    @Test
    void shouldNotLoadFileWhenArtifactNotFound() {
        when(repository.findByArtifactId(artifactId))
                .thenReturn(Optional.empty());

        assertThrows(ArtifactNotFoundException.class,
                () -> service.execute(artifactId.value()));

        verifyNoInteractions(fileStorage);
    }

    @Test
    void shouldPropagateFileStorageException() {
        RuntimeException exception = new RuntimeException("Read failed");

        when(repository.findByArtifactId(artifactId))
                .thenReturn(Optional.of(submission));

        when(fileStorage.load(artifactId))
                .thenThrow(exception);

        RuntimeException result = assertThrows(RuntimeException.class,
                () -> service.execute(artifactId.value()));

        assertSame(exception, result);
    }
}
