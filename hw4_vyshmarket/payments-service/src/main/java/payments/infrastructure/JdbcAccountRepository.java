package payments.infrastructure;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import payments.domain.Account;
import payments.domain.AccountRepository;

import java.util.Optional;

@Repository
public class JdbcAccountRepository implements AccountRepository {
    private final JdbcClient jdbc;

    public JdbcAccountRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean create(String userId) {
        return jdbc.sql("""
                INSERT INTO accounts (user_id) VALUES (:id)
                ON CONFLICT (user_id) DO NOTHING
                """).param("id", userId).update() == 1;
    }

    @Override
    public Optional<Account> find(String userId) {
        return jdbc.sql("SELECT user_id, balance FROM accounts WHERE user_id = :id")
                .param("id", userId).query(Account.class).optional();
    }

    @Override
    public Optional<Account> credit(String userId, long amount) {
        var updated = jdbc.sql("""
                UPDATE accounts SET balance = balance + :amount
                WHERE user_id = :id AND balance <= :maxBefore
                RETURNING user_id, balance
                """).param("amount", amount).param("id", userId)
                .param("maxBefore", Long.MAX_VALUE - amount)
                .query(Account.class).optional();
        if (updated.isEmpty() && find(userId).isPresent()) {
            throw new IllegalArgumentException("Balance limit exceeded");
        }
        return updated;
    }
}
