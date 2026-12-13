package gateway.application.exceptions;

import java.util.UUID;

public class ServiceCommunicationException extends RuntimeException {
    private final int status;
    private final UUID submissionId;

    public ServiceCommunicationException(int status, String message, Throwable cause) {
        this(status, message, cause, null);
    }

    private ServiceCommunicationException(int status, String message,
                                          Throwable cause, UUID submissionId) {
        super(message, cause);
        this.status = status;
        this.submissionId = submissionId;
    }

    public ServiceCommunicationException afterSave(UUID id) {
        return new ServiceCommunicationException(
                status, "Submission saved. " + getMessage(), this, id);
    }

    public int getStatus() {
        return status;
    }

    public UUID getSubmissionId() {
        return submissionId;
    }
}
