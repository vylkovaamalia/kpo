package analysis.application.exceptions;

public class StoreException extends RuntimeException {
    public enum Reason { NOT_FOUND, UNAVAILABLE, TIMEOUT, INVALID_RESPONSE }

    private final Reason reason;

    public StoreException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
