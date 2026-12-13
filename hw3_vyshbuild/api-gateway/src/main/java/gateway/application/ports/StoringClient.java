package gateway.application.ports;

import gateway.application.dto.ArtifactDto;
import gateway.application.dto.SubmissionCommand;
import gateway.application.dto.SubmissionDto;

import java.util.List;
import java.util.UUID;

public interface StoringClient {
    SubmissionDto create(SubmissionCommand command);
    SubmissionDto getSubmission(UUID id);
    List<SubmissionDto> getSubmissions(String assignmentId);
    ArtifactDto download(UUID artifactId);
}
