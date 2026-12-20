package orders.config;

import orders.application.OrderRepository;
import orders.application.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersConfig {
    @Bean
    OrderService orderService(OrderRepository repository) {
        return new OrderService(repository);
    }
}
