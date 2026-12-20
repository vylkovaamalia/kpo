package orders.infrastructure.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@org.springframework.scheduling.annotation.EnableScheduling
@Configuration
public class PaymentQueueConfig {
    public static final String REQUESTS = "payment.requests";

    @Bean
    Queue paymentRequests() {
        return new Queue(REQUESTS, true);
    }
}
