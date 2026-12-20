package orders.application;

import orders.domain.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    void saveWithPaymentRequest(Order order);
    List<Order> findByUser(String userId);
    Optional<Order> findByIdAndUser(UUID id, String userId);
}
