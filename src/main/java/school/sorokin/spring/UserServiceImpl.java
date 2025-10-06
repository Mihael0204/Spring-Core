package school.sorokin.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserServiceImpl implements UserService {
    private final Map<Long, User> users = new HashMap<>();
    private final AtomicLong userIdGen = new AtomicLong(1);

    @Value("${account.default-amount}")
    private BigDecimal defaultAmount;

    private final AccountService accountService;

    public UserServiceImpl(@Lazy AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public Optional<User> createUser(String login) {
        try {
            if (users.values().stream().anyMatch(u -> u.getLogin().equals(login))) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Пользователь с логином " + login + " уже существует");
            return Optional.empty();
        }
        Long id = userIdGen.getAndIncrement();
        User user = new User(id, login);

        users.put(id, user);

        accountService.createAccount(id, defaultAmount)
                .ifPresentOrElse(
                        acc -> System.out.println("Создан счёт: " + acc),
                        () -> System.out.println("Не удалось создать аккаунт — пользователь не найден")
                );
        System.out.println("Пользователь создан: " + user);

        return Optional.of(user);
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }
}