package payments.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.util.UUID;

@Component
public class PaymentRequestListener {
    public record Request(UUID messageId, UUID orderId, String userId, long amount) {}

    private final ObjectMapper mapper;
    private final JdbcClient jdbc;
    private final TransactionTemplate transaction;

    public PaymentRequestListener(ObjectMapper mapper, JdbcClient jdbc,
                                  TransactionTemplate transaction) {
        this.mapper = mapper;
        this.jdbc = jdbc;
        this.transaction = transaction;
    }

    @RabbitListener(queues = PaymentQueueConfig.REQUESTS, ackMode = "AUTO")
    public void receive(Message message) {
        Request request = decode(message);
        // The container acknowledges delivery only after this method returns.
        transaction.executeWithoutResult(status -> save(request));
    }

    private Request decode(Message message) {
        try {
            Request request = mapper.readValue(message.getBody(), Request.class);
            if (request == null || request.messageId() == null || request.orderId() == null
                    || request.userId() == null || request.userId().isBlank() || request.amount() <= 0) {
                throw new AmqpRejectAndDontRequeueException("Invalid payment request");
            }
            return request;
        } catch (IOException error) {
            throw new AmqpRejectAndDontRequeueException("Invalid payment JSON", error);
        }
    }

    private void save(Request request) {
        jdbc.sql("""
                INSERT INTO inbox (message_id, order_id, user_id, amount)
                VALUES (:message, :order, :user, :amount)
                ON CONFLICT DO NOTHING
                """)
                .param("message", request.messageId())
                .param("order", request.orderId())
                .param("user", request.userId())
                .param("amount", request.amount()).update();
    }
}
