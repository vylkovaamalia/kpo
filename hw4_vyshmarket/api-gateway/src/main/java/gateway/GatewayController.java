package gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@RestController
public class GatewayController {
    private static final String USER = "X-User-Id";
    private final RestClient orders;
    private final RestClient payments;

    public GatewayController(@Value("${gateway.orders-url}") String ordersUrl,
                             @Value("${gateway.payments-url}") String paymentsUrl) {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(10));
        orders = RestClient.builder().requestFactory(factory).baseUrl(ordersUrl).build();
        payments = RestClient.builder().requestFactory(factory).baseUrl(paymentsUrl).build();
    }

    @PostMapping("/accounts")
    public ResponseEntity<byte[]> createAccount(@RequestHeader(USER) String user) {
        return forward(payments.post().uri("/accounts"), user);
    }

    @PostMapping(value = "/accounts/top-up", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<byte[]> topUp(@RequestHeader(USER) String user, @RequestBody byte[] body) {
        return forward(payments.post().uri("/accounts/top-up")
                .contentType(MediaType.APPLICATION_JSON).body(body), user);
    }

    @GetMapping("/accounts/balance")
    public ResponseEntity<byte[]> balance(@RequestHeader(USER) String user) {
        return forward(payments.get().uri("/accounts/balance"), user);
    }

    @PostMapping(value = "/orders", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<byte[]> createOrder(@RequestHeader(USER) String user, @RequestBody byte[] body) {
        return forward(orders.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON).body(body), user);
    }

    @GetMapping("/orders")
    public ResponseEntity<byte[]> list(@RequestHeader(USER) String user) {
        return forward(orders.get().uri("/orders"), user);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<byte[]> get(@RequestHeader(USER) String user, @PathVariable("id") UUID id) {
        return forward(orders.get().uri("/orders/{id}", id), user);
    }

    private ResponseEntity<byte[]> forward(RestClient.RequestHeadersSpec<?> request, String user) {
        if (user.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return request.header(USER, user).exchange((sent, response) -> {
            var result = ResponseEntity.status(response.getStatusCode());
            var headers = response.getHeaders();
            if (headers.getContentType() != null) {
                result.contentType(headers.getContentType());
            }
            if (headers.getLocation() != null) {
                result.location(headers.getLocation());
            }
            return result.body(response.getBody().readAllBytes());
        });
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, String>> unavailable(ResourceAccessException error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpTimeoutException || cause instanceof java.net.SocketTimeoutException
                    || cause instanceof java.util.concurrent.TimeoutException) {
                return ResponseEntity.status(504).body(Map.of("message", "Service timed out"));
            }
        }
        return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
    }
}
