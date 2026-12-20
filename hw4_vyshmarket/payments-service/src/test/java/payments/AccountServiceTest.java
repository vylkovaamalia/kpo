package payments;

import org.junit.jupiter.api.Test;
import payments.application.AccountService;
import payments.domain.Account;
import payments.domain.AccountRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {
    private final AccountService service = new AccountService(new TestRepository());

    @Test
    void opensWithZeroBalance() {
        assertEquals(new Account("a", 0), service.create("a"));
    }

    @Test
    void duplicateDoesNotResetBalance() {
        service.create("a");
        service.topUp("a", 100);
        assertThrows(AccountService.AlreadyExists.class, () -> service.create("a"));
        assertEquals(100, service.balance("a").balance());
    }

    @Test
    void addsKopecks() {
        service.create("a");
        service.topUp("a", 150);
        assertEquals(151, service.topUp("a", 1).balance());
    }

    @Test
    void rejectsNonPositiveAmounts() {
        service.create("a");
        assertThrows(IllegalArgumentException.class, () -> service.topUp("a", 0));
        assertThrows(IllegalArgumentException.class, () -> service.topUp("a", -1));
        assertEquals(0, service.balance("a").balance());
    }

    @Test
    void missingAccountIsNotCreatedByTopUp() {
        assertThrows(AccountService.NotFound.class, () -> service.topUp("a", 1));
        assertThrows(AccountService.NotFound.class, () -> service.balance("a"));
    }

    private static class TestRepository implements AccountRepository {
        private final java.util.Map<String, Account> data = new java.util.HashMap<>();

        public boolean create(String id) {
            return data.putIfAbsent(id, new Account(id, 0)) == null;
        }

        public Optional<Account> find(String id) {
            return Optional.ofNullable(data.get(id));
        }

        public Optional<Account> credit(String id, long amount) {
            return Optional.ofNullable(data.computeIfPresent(id,
                    (key, old) -> new Account(key, old.balance() + amount)));
        }
    }
}
