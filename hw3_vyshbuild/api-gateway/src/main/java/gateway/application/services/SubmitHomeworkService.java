package gateway.application.services;

import gateway.application.dto.ReportDto;
import gateway.application.dto.SubmissionCommand;
import gateway.application.dto.SubmissionDto;
import gateway.application.dto.SubmissionResultDto;
import gateway.application.exceptions.ServiceCommunicationException;
import gateway.application.ports.AnalysisClient;
import gateway.application.ports.StoringClient;

public class SubmitHomeworkService {
    private final StoringClient storingClient;
    private final AnalysisClient analysisClient;

    public SubmitHomeworkService(StoringClient storingClient, AnalysisClient analysisClient) {
        this.storingClient = storingClient;
        this.analysisClient = analysisClient;
    }

    public SubmissionResultDto execute(SubmissionCommand command) {
        SubmissionDto submission = storingClient.create(command);
        try {
            ReportDto report = analysisClient.createReport(submission.id());
            if (!submission.id().equals(report.submissionId())) {
                throw new ServiceCommunicationException(
                        502, "Analysis returned a report for another submission", null);
            }
            return new SubmissionResultDto(submission, report);
        } catch (ServiceCommunicationException ex) {
            throw ex.afterSave(submission.id());
        }
    }
}
