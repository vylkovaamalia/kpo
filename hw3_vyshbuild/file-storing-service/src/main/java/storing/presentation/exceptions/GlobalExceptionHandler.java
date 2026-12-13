package storing.presentation.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import storing.application.exceptions.ArtifactNotFoundException;
import storing.application.exceptions.SubmissionNotFoundException;
import storing.domain.repositories.SubmissionNotSavedException;
import storing.presentation.dto.ErrorResponse;

import java.io.IOException;
import java.io.UncheckedIOException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({
            SubmissionNotFoundException.class,
            ArtifactNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFound(
            RuntimeException exception) {

        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidArgument(
            IllegalArgumentException exception) {

        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            Exception exception) {

        return error(HttpStatus.BAD_REQUEST,
                "Invalid or missing request parameter");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFileTooLarge(
            MaxUploadSizeExceededException exception) {

        return error(HttpStatus.PAYLOAD_TOO_LARGE,
                "File size exceeds the allowed limit");
    }

    @ExceptionHandler({
            IOException.class,
            UncheckedIOException.class
    })
    public ResponseEntity<ErrorResponse> handleStorageError(
            Exception exception) {

        logger.error("File storage error", exception);

        return error(HttpStatus.INTERNAL_SERVER_ERROR,
                "Failed to process file");
    }

    @ExceptionHandler(SubmissionNotSavedException.class)
    public ResponseEntity<ErrorResponse> handleSaveError(
            SubmissionNotSavedException exception) {

        logger.error("Submission saving failed", exception);

        return error(HttpStatus.INTERNAL_SERVER_ERROR,
                "Failed to save submission");
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseError(
            DataAccessException exception) {

        logger.error("Database error", exception);

        return error(HttpStatus.SERVICE_UNAVAILABLE,
                "Database operation failed");
    }

    private ResponseEntity<ErrorResponse> error(
            HttpStatus status, String message) {

        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), message));
    }
}
