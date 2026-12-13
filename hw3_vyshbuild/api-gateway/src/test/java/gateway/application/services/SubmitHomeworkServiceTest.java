package gateway.application.services;

import gateway.application.dto.*;
import gateway.application.exceptions.ServiceCommunicationException;
import gateway.application.ports.AnalysisClient;
import gateway.application.ports.StoringClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmitHomeworkServiceTest {
    private final StoringClient store = mock(StoringClient.class);
    private final AnalysisClient analysis = mock(AnalysisClient.class);
    private final SubmitHomeworkService service = new SubmitHomeworkService(store, analysis);
    private final SubmissionCommand command = new SubmissionCommand(
            "student", "hw3", "Main.java", "text/plain", new byte[]{1});
    private final SubmissionDto submission = new SubmissionDto(
            UUID.randomUUID(), "student", "hw3", Instant.now(),
            UUID.randomUUID(), "Main.java", 1, "text/plain");

    private ReportDto report(UUID submissionId, boolean passed) {
        return new ReportDto(UUID.randomUUID(), submissionId, "student", "hw3",
                Instant.now(), passed ? "PASSED" : "FAILED",
                List.of(new CheckDto("Entry point", passed, "main")), passed);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void returnsBothSubmissionAndReport(boolean passed) {
        ReportDto report = report(submission.id(), passed);
        when(store.create(command)).thenReturn(submission);
        when(analysis.createReport(submission.id())).thenReturn(report);

        assertEquals(new SubmissionResultDto(submission, report), service.execute(command));
        var order = inOrder(store, analysis);
        order.verify(store).create(command);
        order.verify(analysis).createReport(submission.id());
    }

    @Test
    void skipsAnalysisWhenStoreFails() {
        var failure = new ServiceCommunicationException(503, "Store unavailable", null);
        when(store.create(command)).thenThrow(failure);

        var error = assertThrows(ServiceCommunicationException.class,
                () -> service.execute(command));

        assertSame(failure, error);
        assertNull(error.getSubmissionId());
        verifyNoInteractions(analysis);
    }

    @ParameterizedTest
    @ValueSource(ints = {503, 504})
    void preservesSubmissionIdWhenAnalysisFails(int status) {
        var failure = new ServiceCommunicationException(status, "Analysis unavailable", null);
        when(store.create(command)).thenReturn(submission);
        when(analysis.createReport(submission.id())).thenThrow(failure);

        var error = assertThrows(ServiceCommunicationException.class,
                () -> service.execute(command));

        assertEquals(status, error.getStatus());
        assertEquals(submission.id(), error.getSubmissionId());
        assertSame(failure, error.getCause());
        verify(store).create(command);
    }

    @Test
    void rejectsUnrelatedReport() {
        when(store.create(command)).thenReturn(submission);
        when(analysis.createReport(submission.id())).thenReturn(report(UUID.randomUUID(), true));

        var error = assertThrows(ServiceCommunicationException.class,
                () -> service.execute(command));

        assertEquals(502, error.getStatus());
        assertEquals(submission.id(), error.getSubmissionId());
    }
}
