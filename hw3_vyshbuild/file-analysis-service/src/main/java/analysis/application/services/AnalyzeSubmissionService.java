package analysis.application.services;

import analysis.application.dto.SourceFile;
import analysis.application.port.ArtifactProvider;
import analysis.domain.models.report.BuildReport;
import analysis.domain.repositories.BuildReportRepository;
import analysis.domain.services.BuildAnalyzer;
import java.util.Optional;
import java.util.UUID;

public final class AnalyzeSubmissionService {
    public record Result(BuildReport report, boolean created) {}

    private final ArtifactProvider provider;
    private final BuildAnalyzer analyzer;
    private final BuildReportRepository repository;

    public AnalyzeSubmissionService(ArtifactProvider provider, BuildAnalyzer analyzer,
                                    BuildReportRepository repository) {
        this.provider = provider;
        this.analyzer = analyzer;
        this.repository = repository;
    }

    public Result execute(UUID submissionId) {
        Optional<BuildReport> existing = repository.findBySubmissionId(submissionId);
        if (existing.isPresent()) {
            return new Result(existing.get(), false);
        }

        SourceFile file = provider.fetch(submissionId);
        BuildReport report = BuildReport.completed(submissionId, file.studentId(),
                file.assignmentId(), analyzer.analyze(file.originalName(), file.content()));

        BuildReport saved = repository.saveIfAbsent(report);
        return new Result(saved, saved.id().equals(report.id()));
    }
}
