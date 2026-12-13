package gateway.application.dto;

import java.util.List;

public record ReportSummaryDto(
        int total,
        long successful,
        List<ReportDto> reports
) {}
