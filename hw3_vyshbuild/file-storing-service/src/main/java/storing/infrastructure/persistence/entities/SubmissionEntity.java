package storing.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "submissions")
public class SubmissionEntity {

    @Id
    private UUID id;

    @Column(name = "student_id", nullable = false, length = 100)
    private String studentId;

    @Column(name = "assignment_id", nullable = false, length = 100)
    private String assignmentId;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    @Column(name = "artifact_id", nullable = false, unique = true)
    private UUID artifactId;

    @Column(name = "original_name", nullable = false, length = 255)
    private String originalName;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(name = "content_type", length = 255)
    private String contentType;

    protected SubmissionEntity() {
    }

    public SubmissionEntity(UUID id,
                            String studentId,
                            String assignmentId,
                            Instant submittedAt,
                            UUID artifactId,
                            String originalName,
                            long fileSize,
                            String contentType) {
        this.id = id;
        this.studentId = studentId;
        this.assignmentId = assignmentId;
        this.submittedAt = submittedAt;
        this.artifactId = artifactId;
        this.originalName = originalName;
        this.fileSize = fileSize;
        this.contentType = contentType;
    }

    public UUID getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public UUID getArtifactId() {
        return artifactId;
    }

    public String getOriginalName() {
        return originalName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public String getContentType() {
        return contentType;
    }
}
