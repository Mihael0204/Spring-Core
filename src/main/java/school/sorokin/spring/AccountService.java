package school.sorokin.spring;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountService {
    Optional<Account> createAccount(Long userId, BigDecimal initialAmount);
    void deposit(Long accountId, BigDecimal amount);
    void withdraw(Long accountId, BigDecimal amount);
    void transfer(Long sourceId, Long targetId, BigDecimal amount);
    void closeAccount(Long accountId);
}
