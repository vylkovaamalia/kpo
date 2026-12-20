package payments.domain;

public record Account(String userId, long balance) {
    public Account {
        if (userId == null || userId.isBlank() || balance < 0) {
            throw new IllegalArgumentException("Invalid account");
        }
    }
}
