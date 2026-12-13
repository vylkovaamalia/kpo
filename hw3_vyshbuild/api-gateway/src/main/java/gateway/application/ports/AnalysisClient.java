package gateway.application.ports;

import gateway.application.dto.ReportDto;
import gateway.application.dto.ReportSummaryDto;

import java.util.UUID;

public interface AnalysisClient {
    ReportDto createReport(UUID submissionId);
    ReportDto getReport(UUID id);
    ReportSummaryDto getSummary(String assignmentId);
}
