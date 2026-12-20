package payments.application;

import payments.domain.Account;
import payments.domain.AccountRepository;

public class AccountService {
    public static class AlreadyExists extends RuntimeException {}
    public static class NotFound extends RuntimeException {}

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public Account create(String userId) {
        Account account = new Account(userId, 0);
        if (!accounts.create(userId)) {
            throw new AlreadyExists();
        }
        return account;
    }

    public Account balance(String userId) {
        return accounts.find(userId).orElseThrow(NotFound::new);
    }

    public Account topUp(String userId, long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        return accounts.credit(userId, amount).orElseThrow(NotFound::new);
    }
}
