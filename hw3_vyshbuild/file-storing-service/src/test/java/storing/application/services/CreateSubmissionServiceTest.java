package storing.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import storing.application.dto.CreateSubmissionRequest;
import storing.application.dto.SubmissionDto;
import storing.application.port.FileStorage;
import storing.domain.models.submission.ArtifactId;
import storing.domain.models.submission.Submission;
import storing.domain.repositories.SubmissionNotSavedException;
import storing.domain.repositories.SubmissionRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateSubmissionServiceTest {

    @Mock
    private SubmissionRepository repository;

    @Mock
    private FileStorage fileStorage;

    private CreateSubmissionService service;

    private final byte[] content = {1, 2, 3, 4};

    private final CreateSubmissionRequest request =
            new CreateSubmissionRequest(
                    "student-42",
                    "hw-3",
                    "solution.zip",
                    "application/zip",
                    content
            );

    @BeforeEach
    void setUp() {
        service = new CreateSubmissionService(repository, fileStorage);
    }

    @Test
    void shouldSaveSubmissionAndArtifact() {
        SubmissionDto result = service.execute(request);

        ArgumentCaptor<Submission> captor =
                ArgumentCaptor.forClass(Submission.class);

        verify(repository).save(captor.capture());

        Submission saved = captor.getValue();

        verify(fileStorage).save(saved.getArtifact().id(), content);
        verify(fileStorage, never()).delete(any());

        assertEquals(saved.getId().value(), result.id());
        assertEquals(saved.getArtifact().id().value(), result.artifactId());
        assertEquals(request.studentId(), result.studentId());
        assertEquals(request.assignmentId(), result.assignmentId());
        assertEquals(request.originalName(), result.originalName());
        assertEquals(request.contentType(), result.contentType());
        assertEquals(content.length, result.size());
    }

    @Test
    void shouldNotSaveInvalidSubmission() {
        CreateSubmissionRequest invalidRequest =
                new CreateSubmissionRequest(
                        "",
                        "hw-3",
                        "solution.zip",
                        "application/zip",
                        content
                );

        assertThrows(IllegalArgumentException.class,
                () -> service.execute(invalidRequest));

        verifyNoInteractions(repository, fileStorage);
    }

    @Test
    void shouldNotSaveSubmissionWhenFileStorageFails() {
        RuntimeException exception =
                new RuntimeException("File storage unavailable");

        doThrow(exception)
                .when(fileStorage).save(any(ArtifactId.class), any(byte[].class));

        RuntimeException result = assertThrows(RuntimeException.class,
                () -> service.execute(request));

        assertSame(exception, result);
        verifyNoInteractions(repository);
    }

    @Test
    void shouldDeleteFileWhenSubmissionNotSaved() {
        SubmissionNotSavedException exception =
                new SubmissionNotSavedException("Save failed", null);

        doThrow(exception)
                .when(repository).save(any(Submission.class));

        SubmissionNotSavedException result =
                assertThrows(SubmissionNotSavedException.class,
                        () -> service.execute(request));

        ArgumentCaptor<ArtifactId> captor =
                ArgumentCaptor.forClass(ArtifactId.class);

        verify(fileStorage).save(captor.capture(), eq(content));
        verify(fileStorage).delete(captor.getValue());

        assertSame(exception, result);
    }

    @Test
    void shouldKeepFileWhenDatabaseResultIsUnknown() {
        RuntimeException exception =
                new RuntimeException("Connection lost");

        doThrow(exception)
                .when(repository).save(any(Submission.class));

        RuntimeException result = assertThrows(RuntimeException.class,
                () -> service.execute(request));

        assertSame(exception, result);
        verify(fileStorage).save(any(ArtifactId.class), eq(content));
        verify(fileStorage, never()).delete(any());
    }

    @Test
    void shouldPreserveOriginalExceptionWhenRollbackFails() {
        SubmissionNotSavedException saveException =
                new SubmissionNotSavedException("Save failed", null);

        RuntimeException rollbackException =
                new RuntimeException("Delete failed");

        doThrow(saveException)
                .when(repository).save(any(Submission.class));

        doThrow(rollbackException)
                .when(fileStorage).delete(any(ArtifactId.class));

        SubmissionNotSavedException result =
                assertThrows(SubmissionNotSavedException.class,
                        () -> service.execute(request));

        assertSame(saveException, result);
        assertEquals(1, result.getSuppressed().length);
        assertSame(rollbackException, result.getSuppressed()[0]);
    }
}
