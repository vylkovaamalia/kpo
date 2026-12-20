package payments.infrastructure.messaging;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

@Component
public class ResultOutboxWorker {
    private record Pending(UUID messageId, String payload) {}

    private final JdbcClient jdbc;
    private final TransactionTemplate transaction;
    private final ResultPublisher publisher;

    public ResultOutboxWorker(JdbcClient jdbc, TransactionTemplate transaction,
                             ResultPublisher publisher) {
        this.jdbc = jdbc;
        this.transaction = transaction;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelay = 1000)
    public void publishPending() {
        for (int i = 0; i < 20; i++) {
            if (!Boolean.TRUE.equals(transaction.execute(status -> sendNext()))) {
                break;
            }
        }
    }

    private boolean sendNext() {
        var next = jdbc.sql("""
                SELECT message_id, payload::text AS payload FROM outbox
                WHERE published_at IS NULL AND event_type IN ('PaymentSucceeded', 'PaymentFailed')
                ORDER BY created_at, message_id LIMIT 1 FOR UPDATE SKIP LOCKED
                """).query(Pending.class).optional();
        if (next.isEmpty()) {
            return false;
        }
        Pending event = next.get();
        publisher.publish(event.messageId(), event.payload());
        jdbc.sql("UPDATE outbox SET published_at = now() WHERE message_id = :id")
                .param("id", event.messageId()).update();
        return true;
    }
}
