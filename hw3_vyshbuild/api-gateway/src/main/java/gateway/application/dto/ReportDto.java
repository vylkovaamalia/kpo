package gateway.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReportDto(
        UUID id,
        UUID submissionId,
        String studentId,
        String assignmentId,
        Instant createdAt,
        String status,
        List<CheckDto> checks,
        boolean successful
) {}
