package storing.domain.repositories;

public class SubmissionNotSavedException extends RuntimeException {

    public SubmissionNotSavedException(String message, Throwable cause) {
        super(message, cause);
    }
}
