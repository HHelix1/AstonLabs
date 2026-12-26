package com.example.userservice;

import com.example.userservice.dao.UserDao;
import com.example.userservice.entity.User;
import com.example.userservice.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(UserServiceApplication.class)
                .web(WebApplicationType.NONE)
                .run(args)) {
            UserService userService = context.getBean(UserService.class);
            logger.info("User Service запущен");
            runMenu(userService);
            logger.info("User Service остановлен");
        } catch (Exception exception) {
            logger.error("Критическая ошибка приложения", exception);
            System.err.println("Ошибка приложения: " + exception.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static void runMenu(UserService userService) {
        while (true) {
            System.out.println("\n========== USER SERVICE ==========");
            System.out.println("1. Создать пользователя");
            System.out.println("2. Найти пользователя по ID");
            System.out.println("3. Показать всех пользователей");
            System.out.println("4. Обновить пользователя");
            System.out.println("5. Удалить пользователя");
            System.out.println("0. Выход");
            int choice = readInt("Выберите действие: ");

            try {
                switch (choice) {
                    case 1 -> createUser(userService);
                    case 2 -> findUser(userService);
                    case 3 -> showAllUsers(userService);
                    case 4 -> updateUser(userService);
                    case 5 -> deleteUser(userService);
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (UserDao.DataAccessException exception) {
                System.out.println("Ошибка работы с базой данных: " + exception.getMessage());
                logger.warn("Операция с БД завершилась ошибкой", exception);
            } catch (IllegalArgumentException exception) {
                System.out.println("Некорректные данные: " + exception.getMessage());
            }
        }
    }

    private static void createUser(UserService userService) {
        String name = readText("Имя: ");
        String email = readText("Email: ");
        int age = readInt("Возраст: ");
        User user = userService.createUser(name, email, age);
        System.out.println("Пользователь создан: " + user);
    }

    private static void findUser(UserService userService) {
        long id = readLong("ID пользователя: ");
        Optional<User> user = userService.getUserById(id);
        System.out.println(user.map(User::toString).orElse("Пользователь не найден."));
    }

    private static void showAllUsers(UserService userService) {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Список пользователей пуст.");
            return;
        }
        users.forEach(System.out::println);
    }

    private static void updateUser(UserService userService) {
        long id = readLong("ID пользователя: ");
        String name = readText("Новое имя: ");
        String email = readText("Новый email: ");
        int age = readInt("Новый возраст: ");
        boolean updated = userService.updateUser(id, name, email, age);
        System.out.println(updated ? "Пользователь обновлён." : "Пользователь не найден.");
    }

    private static void deleteUser(UserService userService) {
        long id = readLong("ID пользователя: ");
        boolean deleted = userService.deleteUser(id);
        System.out.println(deleted ? "Пользователь удалён." : "Пользователь не найден.");
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException exception) {
                System.out.println("Введите целое число.");
            }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            try {
                return Long.parseLong(readText(prompt));
            } catch (NumberFormatException exception) {
                System.out.println("Введите целое число.");
            }
        }
    }
}
