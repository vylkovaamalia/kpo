package orders.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import orders.domain.Order;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class PaymentResultListener {
    public record Result(UUID messageId, UUID orderId, String type) {}

    private final ObjectMapper mapper;
    private final JdbcClient jdbc;

    public PaymentResultListener(ObjectMapper mapper, JdbcClient jdbc) {
        this.mapper = mapper;
        this.jdbc = jdbc;
    }

    @RabbitListener(queues = ResultQueueConfig.RESULTS, ackMode = "AUTO")
    public void receive(Message message) {
        Result result = decode(message);
        Order.Status status = switch (result.type()) {
            case "PaymentSucceeded" -> Order.Status.FINISHED;
            case "PaymentFailed" -> Order.Status.CANCELLED;
            default -> throw new AmqpRejectAndDontRequeueException("Unknown payment result");
        };
        jdbc.sql("""
                UPDATE orders SET status = :status
                WHERE id = :id AND status = 'NEW'
                """).param("status", status.name()).param("id", result.orderId()).update();
    }

    private Result decode(Message message) {
        try {
            Result result = mapper.readValue(message.getBody(), Result.class);
            if (result == null || result.messageId() == null
                    || result.orderId() == null || result.type() == null) {
                throw new AmqpRejectAndDontRequeueException("Invalid payment result");
            }
            return result;
        } catch (IOException error) {
            throw new AmqpRejectAndDontRequeueException("Invalid result JSON", error);
        }
    }
}
