package orders.infrastructure.messaging;

import java.util.UUID;

public interface PaymentPublisher {
    void publish(UUID messageId, String payload);
}
