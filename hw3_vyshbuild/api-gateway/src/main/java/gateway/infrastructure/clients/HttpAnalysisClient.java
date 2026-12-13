package gateway.infrastructure.clients;

import gateway.application.dto.ReportDto;
import gateway.application.dto.ReportSummaryDto;
import gateway.application.ports.AnalysisClient;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

public class HttpAnalysisClient implements AnalysisClient {
    private final RestClient client;
    private final ServiceCall call = new ServiceCall("Analysis");

    public HttpAnalysisClient(RestClient client) {
        this.client = client;
    }

    @Override
    public ReportDto createReport(UUID submissionId) {
        return call.execute(() -> checked(client.post().uri("/reports")
                .body(Map.of("submissionId", submissionId)).retrieve().body(ReportDto.class)));
    }

    @Override
    public ReportDto getReport(UUID id) {
        return call.execute(() -> checked(client.get().uri("/reports/{id}", id)
                .retrieve().body(ReportDto.class)));
    }

    private ReportDto checked(ReportDto report) {
        if (report == null || report.id() == null || report.submissionId() == null
                || report.status() == null || report.checks() == null) {
            throw call.invalidResponse(null);
        }
        return report;
    }

    @Override
    public ReportSummaryDto getSummary(String assignmentId) {
        return call.execute(() -> client.get().uri("/assignments/{id}/reports", assignmentId)
                .retrieve().body(ReportSummaryDto.class));
    }
}
