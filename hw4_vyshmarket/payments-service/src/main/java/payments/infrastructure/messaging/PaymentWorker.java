package payments.infrastructure.messaging;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

@Component
public class PaymentWorker {
    private record Pending(UUID messageId, UUID orderId, String userId, long amount) {}

    private final JdbcClient jdbc;
    private final TransactionTemplate transaction;

    public PaymentWorker(JdbcClient jdbc, TransactionTemplate transaction) {
        this.jdbc = jdbc;
        this.transaction = transaction;
    }

    @Scheduled(fixedDelay = 500)
    public void processPending() {
        for (int i = 0; i < 20; i++) {
            if (!Boolean.TRUE.equals(transaction.execute(status -> processNext()))) {
                break;
            }
        }
    }

    private boolean processNext() {
        var next = jdbc.sql("""
                SELECT message_id, order_id, user_id, amount FROM inbox
                WHERE processed_at IS NULL
                ORDER BY received_at, message_id LIMIT 1 FOR UPDATE SKIP LOCKED
                """).query(Pending.class).optional();
        if (next.isEmpty()) {
            return false;
        }
        Pending payment = next.get();
        boolean paid = debit(payment);
        saveResult(payment, paid);
        jdbc.sql("UPDATE inbox SET processed_at = now() WHERE message_id = :id")
                .param("id", payment.messageId()).update();
        return true;
    }

    private boolean debit(Pending payment) {
        return jdbc.sql("""
                UPDATE accounts SET balance = balance - :amount
                WHERE user_id = :user AND balance >= :amount
                """).param("user", payment.userId())
                .param("amount", payment.amount()).update() == 1;
    }

    private void saveResult(Pending payment, boolean paid) {
        jdbc.sql("""
                INSERT INTO outbox (message_id, order_id, event_type, payload)
                VALUES (:id, :orderId, :type,
                    jsonb_build_object('messageId', CAST(:id AS uuid),
                                       'orderId', CAST(:orderId AS uuid),
                                       'type', CAST(:type AS text)))
                """).param("id", UUID.randomUUID())
                .param("orderId", payment.orderId())
                .param("type", paid ? "PaymentSucceeded" : "PaymentFailed")
                .update();
    }
}
