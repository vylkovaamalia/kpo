package gateway.infrastructure.clients;

import gateway.application.dto.ArtifactDto;
import gateway.application.dto.SubmissionCommand;
import gateway.application.dto.SubmissionDto;
import gateway.application.ports.StoringClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

public class HttpStoringClient implements StoringClient {
    private final RestClient client;
    private final ServiceCall call = new ServiceCall("Storing");

    public HttpStoringClient(RestClient client) {
        this.client = client;
    }

    @Override
    public SubmissionDto create(SubmissionCommand command) {
        var parts = new LinkedMultiValueMap<String, Object>();
        parts.add("studentId", command.studentId());
        parts.add("assignmentId", command.assignmentId());
        parts.add("file", filePart(command));
        return call.execute(() -> checked(client.post().uri("/submissions")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(parts).retrieve().body(SubmissionDto.class)));
    }

    private HttpEntity<byte[]> filePart(SubmissionCommand command) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("file", command.originalName());
        headers.setContentType(command.contentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(command.contentType()));
        return new HttpEntity<>(command.content(), headers);
    }

    private SubmissionDto checked(SubmissionDto submission) {
        if (submission == null || submission.id() == null || submission.artifactId() == null) {
            throw call.invalidResponse(null);
        }
        return submission;
    }

    @Override
    public SubmissionDto getSubmission(UUID id) {
        return call.execute(() -> checked(client.get().uri("/submissions/{id}", id)
                .retrieve().body(SubmissionDto.class)));
    }

    @Override
    public List<SubmissionDto> getSubmissions(String assignmentId) {
        return call.execute(() -> client.get().uri("/assignments/{id}/submissions", assignmentId)
                .retrieve().body(new ParameterizedTypeReference<List<SubmissionDto>>() {}));
    }

    @Override
    public ArtifactDto download(UUID artifactId) {
        return call.execute(() -> {
            var response = client.get().uri("/artifacts/{id}", artifactId)
                    .retrieve().toEntity(byte[].class);
            String name = response.getHeaders().getContentDisposition().getFilename();
            if (name == null || response.getBody() == null) {
                throw call.invalidResponse(null);
            }
            return new ArtifactDto(name, response.getBody());
        });
    }
}
