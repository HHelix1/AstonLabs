package com.example.userservice.dao;

import com.example.userservice.entity.User;
import com.example.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = "spring.kafka.admin.auto-create=false")
@Testcontainers
@DisplayName("Интеграционные тесты UserDao через Spring Data JPA и Testcontainers")
class UserDaoIntegrationTest {
    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("user_service_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private UserDao userDao;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("create(): должен сохранять пользователя в БД, присваивать ID и заполнять createdAt")
    void create_shouldPersistUserAndGenerateId() {
        User user = new User("Иван Иванов", "ivan@example.com", 28);

        User saved = userDao.create(user);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals("Иван Иванов", saved.getName());
        assertEquals("ivan@example.com", saved.getEmail());
        assertEquals(28, saved.getAge());
    }

    @Test
    @DisplayName("create(): должен выбрасывать DataAccessException при дублировании email")
    void create_shouldThrowDataAccessException_whenEmailIsDuplicate() {
        userDao.create(new User("Анна", "duplicate@example.com", 25));
        User duplicate = new User("Мария", "duplicate@example.com", 30);

        assertThrows(UserDao.DataAccessException.class, () -> userDao.create(duplicate));
    }

    @Test
    @DisplayName("findById(): должен возвращать пользователя, если он существует")
    void findById_shouldReturnUser_whenExists() {
        User created = userDao.create(new User("Петр Петров", "petr@example.com", 35));

        Optional<User> found = userDao.findById(created.getId());

        assertTrue(found.isPresent());
        assertEquals(created.getId(), found.get().getId());
        assertEquals("Петр Петров", found.get().getName());
        assertEquals("petr@example.com", found.get().getEmail());
        assertEquals(35, found.get().getAge());
    }

    @Test
    @DisplayName("findById(): должен возвращать Optional.empty(), если пользователь не найден")
    void findById_shouldReturnEmpty_whenNotExists() {
        assertTrue(userDao.findById(999L).isEmpty());
    }

    @Test
    @DisplayName("findAll(): должен возвращать всех пользователей в порядке возрастания ID")
    void findAll_shouldReturnAllUsersOrderedById() {
        userDao.create(new User("Первый", "first@example.com", 20));
        userDao.create(new User("Второй", "second@example.com", 21));
        userDao.create(new User("Третий", "third@example.com", 22));

        List<User> users = userDao.findAll();

        assertEquals(3, users.size());
        assertEquals("Первый", users.get(0).getName());
        assertEquals("Второй", users.get(1).getName());
        assertEquals("Третий", users.get(2).getName());
    }

    @Test
    @DisplayName("findAll(): должен возвращать пустой список, если таблица пуста")
    void findAll_shouldReturnEmptyList_whenTableIsEmpty() {
        assertTrue(userDao.findAll().isEmpty());
    }

    @Test
    @DisplayName("update(): должен обновлять поля пользователя, не изменяя createdAt")
    void update_shouldModifyFieldsAndKeepCreatedAt() {
        User created = userDao.create(new User("Старое Имя", "old@example.com", 40));
        LocalDateTime originalCreatedAt = userDao.findById(created.getId())
                .orElseThrow()
                .getCreatedAt();

        boolean updated = userDao.update(created.getId(), "Новое Имя", "new@example.com", 41);

        assertTrue(updated);
        User afterUpdate = userDao.findById(created.getId()).orElseThrow();
        assertEquals("Новое Имя", afterUpdate.getName());
        assertEquals("new@example.com", afterUpdate.getEmail());
        assertEquals(41, afterUpdate.getAge());
        assertEquals(originalCreatedAt, afterUpdate.getCreatedAt());
    }

    @Test
    @DisplayName("update(): должен возвращать false при попытке обновить несуществующего пользователя")
    void update_shouldReturnFalse_whenUserDoesNotExist() {
        assertFalse(userDao.update(777L, "Имя", "mail@example.com", 25));
    }

    @Test
    @DisplayName("update(): должен выбрасывать DataAccessException при обновлении email на уже занятый")
    void update_shouldThrowDataAccessException_whenEmailConflicts() {
        userDao.create(new User("Первый", "first@example.com", 20));
        User second = userDao.create(new User("Второй", "second@example.com", 25));

        assertThrows(UserDao.DataAccessException.class,
                () -> userDao.update(second.getId(), "Второй", "first@example.com", 25));
    }

    @Test
    @DisplayName("delete(): должен удалять существующего пользователя из БД")
    void delete_shouldRemoveUser_whenExists() {
        User created = userDao.create(new User("Удаляемый", "delete@example.com", 33));

        assertTrue(userDao.delete(created.getId()));
        assertTrue(userDao.findById(created.getId()).isEmpty());
    }

    @Test
    @DisplayName("delete(): должен возвращать false при попытке удалить несуществующего пользователя")
    void delete_shouldReturnFalse_whenUserDoesNotExist() {
        assertFalse(userDao.delete(888L));
    }
}
