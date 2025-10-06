package school.sorokin.spring;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.IntStream;

@Component
public class OperationsConsoleListener {
    private final UserService userService;
    private final AccountService accountService;
    private final Scanner scanner = new Scanner(System.in);
    private final List<String> availableCommands =
            IntStream.rangeClosed(0, 8)
                    .mapToObj(String::valueOf)
                    .toList();

    public OperationsConsoleListener(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
    }

    public void run() {
        while (true) {
            System.out.println("Выберите номер операции:");
            System.out.println("1-Создать пользователя\n2-Показать всех пользователей\n3-Создать счёт\n4-Пополнить счёт\n5-Снять деньги\n6-Перевести\n7-Закрыть счёт\n0-Закрыть приложение");

            String command = scanner.nextLine().trim();

            try {
                switch (validateCommand(command)) {
                    case "1" -> handleUserCreate();
                    case "2" -> handleShowAllUsers();
                    case "3" -> handleAccountCreate();
                    case "4" -> handleDeposit();
                    case "5" -> handleWithdraw();
                    case "6" -> handleTransfer();
                    case "7" -> handleCloseAccount();
                    case "0" -> {
                        System.exit(0);
                    }
                    default -> System.out.println("Неизвестная команда: " + command);
                }
            } catch (WrongCommandException e) {
                System.out.println("Ошибка при исполнении программы " + command + ": " + e.getMessage());
            }
        }
    }

    private void handleUserCreate() {
        System.out.println("Введите имя нового пользователя:");
        String login = scanner.nextLine().trim();
        userService.createUser(login);
    }

    private void handleShowAllUsers() {
        System.out.println("Список всех пользователей:");
        userService.getAllUsers().forEach(System.out::println);
    }

    private void handleAccountCreate() {
        System.out.println("Введите ID пользователя, для которого нужно создать счёт:");
        try {
        Long userId = Long.parseLong(scanner.nextLine().trim());
        Optional<Account> account = accountService.createAccount(userId, BigDecimal.valueOf(0));
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число, а не текст!");
        }
    }

    private void handleDeposit() {
        System.out.println("Введите ID счёта:");
        Long accId = Long.parseLong(scanner.nextLine().trim());
        System.out.println("Введите сумму для пополнения:");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
        accountService.deposit(accId, amount);
    }

    private void handleWithdraw() {
        System.out.println("Введите ID счёта с которого снимать:");
        Long accId = Long.parseLong(scanner.nextLine().trim());
        System.out.println("Введите сумму для снятия:");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
        accountService.withdraw(accId, amount);
    }

    private void handleTransfer() {
        System.out.println("Введите ID исходного аккаунта:");
        Long srcId = Long.parseLong(scanner.nextLine().trim());
        System.out.println("Введите ID целевого аккаунта:");
        Long dstId = Long.parseLong(scanner.nextLine().trim());
        System.out.println("Введите сумму для перевода:");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
        accountService.transfer(srcId, dstId, amount);
        System.out.println("Сумма " + amount + " переведена со счёта с ID " + srcId + " на счёт с ID " + dstId);
    }

    private void handleCloseAccount() {
        System.out.println("Введите ID счёта для закрытия:");
        Long accId = Long.parseLong(scanner.nextLine().trim());
        accountService.closeAccount(accId);
    }

    public String validateCommand(String command) throws WrongCommandException {
        if (availableCommands.contains(command)) {
            return command;
        } else {
            return String.format("Неизвестная команда: %s", command);
        }
    }
}