package payments.presentation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import payments.application.AccountService;

@RestControllerAdvice
public class AccountExceptionHandler {
    public record Error(String message) {}

    @ExceptionHandler(AccountService.AlreadyExists.class)
    public ResponseEntity<Error> duplicate() {
        return ResponseEntity.status(409).body(new Error("Account already exists"));
    }

    @ExceptionHandler(AccountService.NotFound.class)
    public ResponseEntity<Error> missing() {
        return ResponseEntity.status(404).body(new Error("Account not found"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Error> invalid(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(new Error(error.getMessage()));
    }
}
