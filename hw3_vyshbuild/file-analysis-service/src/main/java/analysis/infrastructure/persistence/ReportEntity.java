package analysis.infrastructure.persistence;

import analysis.domain.models.report.BuildReport;
import analysis.domain.models.report.BuildStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "build_reports")
public class ReportEntity {
    @Id
    private UUID id;
    @Column(name = "submission_id", unique = true, nullable = false)
    private UUID submissionId;
    @Column(name = "student_id", length = 100, nullable = false)
    private String studentId;
    @Column(name = "assignment_id", length = 100, nullable = false)
    private String assignmentId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private BuildStatus status;

    @ElementCollection
    @CollectionTable(name = "check_results", joinColumns = @JoinColumn(name = "report_id"))
    @OrderColumn(name = "position_index")
    private List<CheckValue> checks = new ArrayList<>();

    protected ReportEntity() {}

    void addChecks(BuildReport report) {
        report.checks().stream().map(CheckValue::new).forEach(checks::add);
    }

    BuildReport toDomain() {
        return new BuildReport(id, submissionId, studentId, assignmentId, createdAt, status,
                checks.stream().map(CheckValue::toDomain).toList());
    }
}
