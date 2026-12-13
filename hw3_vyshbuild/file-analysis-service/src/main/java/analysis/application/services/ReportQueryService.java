package analysis.application.services;

import analysis.domain.models.report.BuildReport;
import analysis.domain.repositories.BuildReportRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class ReportQueryService {
    private final BuildReportRepository repository;

    public ReportQueryService(BuildReportRepository repository) {
        this.repository = repository;
    }

    public Optional<BuildReport> findById(UUID id) {
        return repository.findById(id);
    }

    public List<BuildReport> findByAssignmentId(String assignmentId) {
        return repository.findByAssignmentId(assignmentId);
    }
}
