package analysis.infrastructure.clients;

import analysis.application.dto.SourceFile;
import analysis.application.exceptions.StoreException;
import analysis.application.port.ArtifactProvider;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.*;

import java.net.SocketTimeoutException;
import java.util.UUID;

import static analysis.application.exceptions.StoreException.Reason.*;

public final class HttpArtifactProvider implements ArtifactProvider {
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Metadata(UUID id, String studentId, String assignmentId,
                            UUID artifactId, String originalName, Long size) {}

    private final RestClient client;

    public HttpArtifactProvider(RestClient client) {
        this.client = client;
    }

    @Override
    public SourceFile fetch(UUID submissionId) {
        try {
            Metadata data = metadata(submissionId);
            byte[] content = download(data);
            return new SourceFile(data.studentId(), data.assignmentId(), data.originalName(), content);
        } catch (ResourceAccessException ex) {
            if (ex.contains(SocketTimeoutException.class)) {
                throw new StoreException(TIMEOUT, "Store timed out", ex);
            }
            throw new StoreException(UNAVAILABLE, "Store is unreachable", ex);
        } catch (HttpServerErrorException ex) {
            throw new StoreException(UNAVAILABLE, "Store failed to serve the request", ex);
        } catch (RestClientException ex) {
            throw new StoreException(INVALID_RESPONSE, "Unexpected Store response", ex);
        }
    }

    private Metadata metadata(UUID id) {
        try {
            Metadata data = client.get().uri("/submissions/{id}", id)
                    .retrieve().body(Metadata.class);
            if (data == null || !id.equals(data.id()) || data.artifactId() == null
                    || blank(data.studentId()) || blank(data.assignmentId())
                    || blank(data.originalName()) || data.size() == null || data.size() < 0) {
                throw new StoreException(INVALID_RESPONSE, "Invalid submission metadata", null);
            }
            return data;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new StoreException(NOT_FOUND, "Submission not found: " + id, ex);
        }
    }

    private byte[] download(Metadata data) {
        ResponseEntity<byte[]> response = client.get().uri("/artifacts/{id}", data.artifactId())
                .retrieve().toEntity(byte[].class);
        byte[] content = response.getBody() == null ? new byte[0] : response.getBody();
        if (response.getStatusCode().value() != 200 || content.length != data.size()) {
            throw new StoreException(INVALID_RESPONSE, "Invalid artifact response", null);
        }
        return content;
    }

    private static boolean blank(String text) {
        return text == null || text.isBlank();
    }
}
