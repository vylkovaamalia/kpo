package orders.presentation;

import com.fasterxml.jackson.databind.JsonNode;
import orders.application.OrderService;
import orders.domain.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Order> create(@RequestHeader("X-User-Id") String userId,
                                        @RequestBody JsonNode body) {
        JsonNode amount = body.path("amount");
        if (!amount.isIntegralNumber() || !amount.canConvertToLong()) {
            throw new IllegalArgumentException("Amount must be an integer in kopecks");
        }
        Order order = service.create(normalize(userId), amount.longValue(),
                body.path("description").textValue());
        return ResponseEntity.created(URI.create("/orders/" + order.id())).body(order);
    }

    @GetMapping
    public List<Order> list(@RequestHeader("X-User-Id") String userId) {
        return service.list(normalize(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> get(@RequestHeader("X-User-Id") String userId,
                                     @PathVariable("id") UUID id) {
        return ResponseEntity.of(service.get(id, normalize(userId)));
    }

    private String normalize(String userId) {
        if (userId.isBlank()) {
            throw new IllegalArgumentException("X-User-Id is required");
        }
        return userId.strip();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> invalid(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("message", error.getMessage()));
    }
}
