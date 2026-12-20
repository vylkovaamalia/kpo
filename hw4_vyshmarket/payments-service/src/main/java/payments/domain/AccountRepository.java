package payments.domain;

import java.util.Optional;

public interface AccountRepository {
    boolean create(String userId);
    Optional<Account> find(String userId);
    Optional<Account> credit(String userId, long amount);
}
