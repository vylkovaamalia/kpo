package orders.infrastructure.messaging;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class RabbitPaymentPublisher implements PaymentPublisher {
    private final RabbitTemplate rabbit;

    public RabbitPaymentPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    @Override
    public void publish(UUID messageId, String payload) {
        var properties = new MessageProperties();
        properties.setMessageId(messageId.toString());
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        var message = new Message(payload.getBytes(StandardCharsets.UTF_8), properties);
        // Each attempt has a distinct correlation ID. The event ID stays the same.
        var confirmation = new CorrelationData(UUID.randomUUID().toString());
        rabbit.send("", PaymentQueueConfig.REQUESTS, message, confirmation);
        var result = confirmation.getFuture().orTimeout(5, TimeUnit.SECONDS).join();
        if (!result.isAck() || confirmation.getReturned() != null) {
            throw new IllegalStateException("Payment request was not routed and confirmed");
        }
    }
}
