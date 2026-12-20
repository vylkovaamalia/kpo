package payments.presentation;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import payments.application.AccountService;
import payments.domain.Account;

@RestController
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account create(@RequestHeader("X-User-Id") String userId) {
        return service.create(normalize(userId));
    }

    @GetMapping("/balance")
    public Account balance(@RequestHeader("X-User-Id") String userId) {
        return service.balance(normalize(userId));
    }

    @PostMapping("/top-up")
    public Account topUp(@RequestHeader("X-User-Id") String userId,
                         @RequestBody JsonNode body) {
        JsonNode amount = body.path("amount");
        if (!amount.isIntegralNumber() || !amount.canConvertToLong()) {
            throw new IllegalArgumentException("Amount must be an integer in kopecks");
        }
        return service.topUp(normalize(userId), amount.longValue());
    }

    private String normalize(String userId) {
        if (userId.isBlank()) {
            throw new IllegalArgumentException("X-User-Id is required");
        }
        return userId.strip();
    }
}
