package orders.domain;

import java.util.Objects;
import java.util.UUID;

public record Order(UUID id, String userId, long amount, String description, Status status) {
    public enum Status { NEW, FINISHED, CANCELLED }

    public Order {
        Objects.requireNonNull(id);
        Objects.requireNonNull(status);
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }
    }

    public static Order create(String userId, long amount, String description) {
        return new Order(UUID.randomUUID(), userId, amount, description, Status.NEW);
    }
}
