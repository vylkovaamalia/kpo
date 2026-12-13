package analysis.domain.repositories;

import analysis.domain.models.report.BuildReport;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BuildReportRepository {
    BuildReport saveIfAbsent(BuildReport report);
    Optional<BuildReport> findBySubmissionId(UUID submissionId);
    Optional<BuildReport> findById(UUID id);
    List<BuildReport> findByAssignmentId(String assignmentId);
}
