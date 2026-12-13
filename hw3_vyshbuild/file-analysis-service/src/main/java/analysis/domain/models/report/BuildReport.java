package analysis.domain.models.report;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record BuildReport(UUID id, UUID submissionId, String studentId,
                          String assignmentId, Instant createdAt,
                          BuildStatus status, List<CheckResult> checks) {

    public BuildReport {
        Objects.requireNonNull(id);
        Objects.requireNonNull(submissionId);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(status);
        if (studentId == null || studentId.isBlank()
                || assignmentId == null || assignmentId.isBlank()) {
            throw new IllegalArgumentException("Student and assignment are required");
        }
        checks = List.copyOf(checks);
        if (checks.isEmpty() || (status != BuildStatus.ERROR && status != outcome(checks))) {
            throw new IllegalArgumentException("Invalid report checks");
        }
    }

    public static BuildReport completed(UUID submissionId, String studentId,
                                        String assignmentId, List<CheckResult> checks) {
        return new BuildReport(UUID.randomUUID(), submissionId, studentId,
                assignmentId, Instant.now(), outcome(checks), checks);
    }

    private static BuildStatus outcome(List<CheckResult> checks) {
        return checks.stream().allMatch(CheckResult::passed)
                ? BuildStatus.PASSED : BuildStatus.FAILED;
    }

    public boolean isSuccessful() {
        return status == BuildStatus.PASSED;
    }
}
