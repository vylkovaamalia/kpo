package analysis.infrastructure.persistence;

import analysis.domain.models.report.BuildReport;
import analysis.domain.repositories.BuildReportRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaBuildReportRepository implements BuildReportRepository {
    private final EntityManager manager;

    public JpaBuildReportRepository(EntityManager manager) {
        this.manager = manager;
    }

    @Override
    @Transactional
    public BuildReport saveIfAbsent(BuildReport report) {
        int inserted = insertHeader(report);
        if (inserted == 0) {
            return findBySubmissionId(report.submissionId()).orElseThrow();
        }
        // Hibernate persists the ordered collection when this transaction commits.
        ReportEntity entity = manager.find(ReportEntity.class, report.id());
        entity.addChecks(report);
        return entity.toDomain();
    }

    private int insertHeader(BuildReport report) {
        return manager.createNativeQuery("""
                INSERT INTO build_reports
                    (id, submission_id, student_id, assignment_id, created_at, status)
                VALUES (:id, :submission, :student, :assignment, :created, :status)
                ON CONFLICT (submission_id) DO NOTHING
                """)
                .setParameter("id", report.id())
                .setParameter("submission", report.submissionId())
                .setParameter("student", report.studentId())
                .setParameter("assignment", report.assignmentId())
                .setParameter("created", report.createdAt())
                .setParameter("status", report.status().name())
                .executeUpdate();
    }

    @Override
    public Optional<BuildReport> findBySubmissionId(UUID submissionId) {
        return manager.createQuery("""
                select r from ReportEntity r left join fetch r.checks
                where r.submissionId = :id
                """, ReportEntity.class)
                .setParameter("id", submissionId)
                .getResultList().stream().findFirst().map(ReportEntity::toDomain);
    }

    @Override
    public Optional<BuildReport> findById(UUID id) {
        return Optional.ofNullable(manager.find(ReportEntity.class, id))
                .map(ReportEntity::toDomain);
    }

    @Override
    public List<BuildReport> findByAssignmentId(String assignmentId) {
        return manager.createQuery("""
                select r from ReportEntity r left join fetch r.checks
                where r.assignmentId = :id order by r.createdAt, r.id
                """, ReportEntity.class)
                .setParameter("id", assignmentId)
                .getResultList().stream().map(ReportEntity::toDomain).toList();
    }
}
