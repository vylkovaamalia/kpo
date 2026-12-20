package orders.application;

import orders.domain.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OrderService {
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public Order create(String userId, long amount, String description) {
        Order order = Order.create(userId, amount, description);
        repository.saveWithPaymentRequest(order);
        return order;
    }

    public List<Order> list(String userId) {
        return repository.findByUser(userId);
    }

    public Optional<Order> get(UUID id, String userId) {
        return repository.findByIdAndUser(id, userId);
    }
}
