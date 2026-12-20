package payments.infrastructure.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@org.springframework.scheduling.annotation.EnableScheduling
@Configuration
public class ResultQueueConfig {
    public static final String RESULTS = "payment.results";

    @Bean
    Queue paymentResults() {
        return new Queue(RESULTS, true);
    }
}
