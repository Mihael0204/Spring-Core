package school.sorokin.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AccountServiceImpl implements AccountService {
    private final Map<Long, Account> accounts = new HashMap<>();
    private final AtomicLong accIdGen = new AtomicLong(1);

    @Value("${account.transfer-commission}")
    private BigDecimal commissionPercent;

    private final UserService userService;

    public AccountServiceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public Optional<Account> createAccount(Long userId, BigDecimal initialAmount) {
        Optional<Account> acc =  userService.findById(userId).map(user -> {

            Long id = accIdGen.getAndIncrement();
            Account account = new Account(id, userId, initialAmount);
            accounts.put(id, account);

            user.getAccountList().add(account);
            return account;
        });

        if (acc.isEmpty()) {
            System.out.println("Пользователя с таким ID - " + userId + " не существует!");
        }

        return acc;
    }

    @Override
    public void deposit(Long accountId, BigDecimal amount) {
        try {
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Сумма должна быть положительной");
            }
            Account acc = getAccountOrThrow(accountId);
            acc.setMoneyAmount(acc.getMoneyAmount().add(amount));
            System.out.println("Сумма " + amount + " зачислена на счет ID: " + accountId);
        } catch (NoSuchElementException e) {
            System.out.println("Счёт с таким ID - " + accountId + " не существует!");
        }
    }

    @Override
    public void withdraw(Long accountId, BigDecimal amount) {
        Account acc = null;
        try {
            acc = getAccountOrThrow(accountId);
            if (amount.compareTo(acc.getMoneyAmount()) > 0) {
                throw new IllegalStateException();
            }
            acc.setMoneyAmount(acc.getMoneyAmount().subtract(amount));
            System.out.println("Снято " + amount + " со счёта с ID: " + accountId);
        } catch (NoSuchElementException e) {
            System.out.println("Счёт с таким ID - " + accountId + " не существует!");
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: недостаточно средств на счету ID " + accountId +
                    ". Доступная сумма: " + acc.getMoneyAmount());
        }
    }

    @Override
    public void transfer(Long sourceId, Long targetId, BigDecimal amount) {
        Account src = getAccountOrThrow(sourceId);
        Account dst = getAccountOrThrow(targetId);

        BigDecimal finalAmount = amount;
        if (!src.getUserId().equals(dst.getUserId())) {
            BigDecimal commission = amount.multiply(commissionPercent).divide(BigDecimal.valueOf(100));
            finalAmount = amount.subtract(commission);
        }

        if (src.getMoneyAmount().compareTo(amount) < 0) {
            throw new IllegalStateException("Ошибка: недостаточно средств на счёте ID " + sourceId);
        }

        src.setMoneyAmount(src.getMoneyAmount().subtract(amount));
        dst.setMoneyAmount(dst.getMoneyAmount().add(finalAmount));
    }

    @Override
    public void closeAccount(Long accountId) {
        try {
            Account acc = getAccountOrThrow(accountId);
            User user = userService.findById(acc.getUserId()).orElseThrow();

            if (user.getAccountList().size() == 1) {
                throw new IllegalStateException();
            }

            Account target = user.getAccountList().stream()
                    .filter(a -> !a.getId().equals(accountId))
                    .findFirst()
                    .orElseThrow();

            target.setMoneyAmount(target.getMoneyAmount().add(acc.getMoneyAmount()));
            user.getAccountList().remove(acc);
            accounts.remove(accountId);
            System.out.println("Счёт с ID " + acc.getId() + " был закрыт. Средства переведены на счёт " + target.getId());
        } catch (IllegalStateException e) {
            System.out.println("Нельзя закрыть единственный счёт пользователя");
        } catch (NoSuchElementException e) {
            System.out.println("Счёт с таким ID - " + accountId + " не существует!");
        }
    }

    private Account getAccountOrThrow(Long id) {
        Account acc = accounts.get(id);
        if (acc == null) throw new NoSuchElementException("Счёт с ID " + id + " не найден");
        return acc;
    }
}