package gateway.presentation.exceptions;

import gateway.application.exceptions.ServiceCommunicationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ErrorResponse(int status, String message, UUID submissionId) {}

    @ExceptionHandler(ServiceCommunicationException.class)
    public ResponseEntity<ErrorResponse> downstream(ServiceCommunicationException ex) {
        return error(ex.getStatus(), ex.getMessage(), ex.getSubmissionId());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> validation(ResponseStatusException ex) {
        return error(ex.getStatusCode().value(), ex.getReason(), null);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> tooLarge() {
        return error(413, "Maximum file size is 10 MB, maximum request size is 12 MB", null);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, ServletRequestBindingException.class,
            MethodArgumentTypeMismatchException.class, MissingServletRequestPartException.class,
            MultipartException.class, InvalidMediaTypeException.class})
    public ResponseEntity<ErrorResponse> invalidRequest() {
        return error(400, "Invalid request. Check required fields, file and ID format", null);
    }

    private ResponseEntity<ErrorResponse> error(int status, String message, UUID submissionId) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, message, submissionId));
    }
}
