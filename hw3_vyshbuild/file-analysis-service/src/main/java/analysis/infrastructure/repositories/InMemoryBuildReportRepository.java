package analysis.infrastructure.repositories;

import analysis.domain.models.report.BuildReport;
import analysis.domain.repositories.BuildReportRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryBuildReportRepository implements BuildReportRepository {
    private final ConcurrentHashMap<UUID, BuildReport> reports = new ConcurrentHashMap<>();

    @Override
    public BuildReport saveIfAbsent(BuildReport report) {
        BuildReport existing = reports.putIfAbsent(report.submissionId(), report);
        return existing == null ? report : existing;
    }

    @Override
    public Optional<BuildReport> findBySubmissionId(UUID submissionId) {
        return Optional.ofNullable(reports.get(submissionId));
    }

    @Override
    public Optional<BuildReport> findById(UUID id) {
        return reports.values().stream().filter(r -> r.id().equals(id)).findFirst();
    }

    @Override
    public List<BuildReport> findByAssignmentId(String assignmentId) {
        return reports.values().stream()
                .filter(r -> r.assignmentId().equals(assignmentId)).toList();
    }
}
