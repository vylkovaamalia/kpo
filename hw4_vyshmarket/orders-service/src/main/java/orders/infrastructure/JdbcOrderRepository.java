package orders.infrastructure;

import orders.application.OrderRepository;
import orders.domain.Order;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcOrderRepository implements OrderRepository {
    private final JdbcClient jdbc;
    private final TransactionTemplate transaction;

    public JdbcOrderRepository(JdbcClient jdbc, TransactionTemplate transaction) {
        this.jdbc = jdbc;
        this.transaction = transaction;
    }

    @Override
    public void saveWithPaymentRequest(Order order) {
        transaction.executeWithoutResult(status -> {
            insertOrder(order);
            insertPaymentRequest(order);
        });
    }

    private void insertOrder(Order order) {
        jdbc.sql("""
                INSERT INTO orders (id, user_id, amount, description, status)
                VALUES (:id, :user, :amount, :description, :status)
                """)
                .param("id", order.id())
                .param("user", order.userId())
                .param("amount", order.amount())
                .param("description", order.description())
                .param("status", order.status().name())
                .update();
    }

    private void insertPaymentRequest(Order order) {
        jdbc.sql("""
                INSERT INTO outbox (message_id, order_id, event_type, payload)
                VALUES (:message, :id, 'PaymentRequested',
                    jsonb_build_object('messageId', CAST(:message AS uuid),
                                       'orderId', CAST(:id AS uuid),
                                       'userId', CAST(:user AS text),
                                       'amount', CAST(:amount AS bigint)))
                """)
                .param("message", UUID.randomUUID())
                .param("id", order.id())
                .param("user", order.userId())
                .param("amount", order.amount())
                .update();
    }

    @Override
    public List<Order> findByUser(String userId) {
        return jdbc.sql("""
                SELECT id, user_id, amount, description, status
                FROM orders WHERE user_id = :user ORDER BY created_at DESC, id
                """).param("user", userId).query(Order.class).list();
    }

    @Override
    public Optional<Order> findByIdAndUser(UUID id, String userId) {
        return jdbc.sql("""
                SELECT id, user_id, amount, description, status
                FROM orders WHERE id = :id AND user_id = :user
                """).param("id", id).param("user", userId).query(Order.class).optional();
    }
}
