package payments.infrastructure.messaging;

import java.util.UUID;

public interface ResultPublisher {
    void publish(UUID messageId, String payload);
}
