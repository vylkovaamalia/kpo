package payments.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import payments.application.AccountService;
import payments.domain.AccountRepository;

@Configuration
public class PaymentsConfig {
    @Bean
    AccountService accountService(AccountRepository accounts) {
        return new AccountService(accounts);
    }
}
