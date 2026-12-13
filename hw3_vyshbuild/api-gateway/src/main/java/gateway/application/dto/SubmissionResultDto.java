package gateway.application.dto;

public record SubmissionResultDto(
        SubmissionDto submission,
        ReportDto report
) {}
