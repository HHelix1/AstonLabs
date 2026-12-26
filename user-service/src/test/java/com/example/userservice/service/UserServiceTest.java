package com.example.userservice.service;

import com.example.userservice.dao.UserDao;
import com.example.userservice.entity.User;
import com.example.userservice.messaging.UserEventPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Юнит-тесты UserService с использованием JUnit 5 и Mockito")
class UserServiceTest {

    @Mock
    private UserDao userDao;

    @Mock
    private UserEventPublisher userEventPublisher;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("createUser(): должен валидировать, обрезать пробелы и сохранять пользователя через DAO")
    void createUser_shouldValidateAndDelegateToDao() {
        User expectedUser = new User("Алексей", "alex@example.com", 30);
        when(userDao.create(any(User.class))).thenReturn(expectedUser);

        User actual = userService.createUser("  Алексей  ", "  alex@example.com  ", 30);

        assertSame(expectedUser, actual);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao, times(1)).create(captor.capture());
        User passedUser = captor.getValue();
        assertEquals("Алексей", passedUser.getName());
        assertEquals("alex@example.com", passedUser.getEmail());
        assertEquals(30, passedUser.getAge());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("createUser(): должен выбрасывать исключение при пустом имени")
    void createUser_shouldThrowException_whenNameIsBlank(String invalidName) {
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(invalidName, "valid@example.com", 25));

        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("createUser(): должен выбрасывать исключение при null имени или длине > 100")
    void createUser_shouldThrowException_whenNameIsNullOrTooLong() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(null, "valid@example.com", 25));

        String longName = "A".repeat(101);
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(longName, "valid@example.com", 25));

        verifyNoInteractions(userDao);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "invalid-email", "user@", "@domain.com", "user@domain", "user name@domain.com"})
    @DisplayName("createUser(): должен выбрасывать исключение при некорректном email")
    void createUser_shouldThrowException_whenEmailIsInvalid(String invalidEmail) {
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser("Иван", invalidEmail, 25));

        verifyNoInteractions(userDao);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -50, 151, 200})
    @DisplayName("createUser(): должен выбрасывать исключение при возрасте вне диапазона [0..150]")
    void createUser_shouldThrowException_whenAgeIsOutOfRange(int invalidAge) {
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser("Иван", "ivan@example.com", invalidAge));

        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("getUserById(): должен возвращать пользователя при валидном ID")
    void getUserById_shouldReturnUser_whenIdIsValid() {
        User user = new User("Ольга", "olga@example.com", 27);
        when(userDao.findById(1L)).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserById(1L);

        assertTrue(result.isPresent());
        assertEquals("Ольга", result.get().getName());
        verify(userDao, times(1)).findById(1L);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, -100L})
    @DisplayName("getUserById(): должен выбрасывать исключение при неположительном ID")
    void getUserById_shouldThrowException_whenIdIsNotPositive(long invalidId) {
        assertThrows(IllegalArgumentException.class, () -> userService.getUserById(invalidId));

        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("getAllUsers(): должен возвращать список пользователей из DAO")
    void getAllUsers_shouldReturnAllUsersFromDao() {
        List<User> expectedList = List.of(
                new User("User 1", "u1@example.com", 20),
                new User("User 2", "u2@example.com", 22)
        );
        when(userDao.findAll()).thenReturn(expectedList);

        List<User> actualList = userService.getAllUsers();

        assertEquals(2, actualList.size());
        assertEquals(expectedList, actualList);
        verify(userDao, times(1)).findAll();
    }

    @Test
    @DisplayName("updateUser(): должен валидировать данные и вызывать update у DAO")
    void updateUser_shouldValidateAndCallDaoUpdate() {
        when(userDao.update(5L, "Новое Имя", "new@example.com", 32)).thenReturn(true);

        boolean result = userService.updateUser(5L, "  Новое Имя  ", "  new@example.com  ", 32);

        assertTrue(result);
        verify(userDao, times(1)).update(5L, "Новое Имя", "new@example.com", 32);
    }

    @Test
    @DisplayName("updateUser(): должен возвращать false, если DAO не нашел пользователя")
    void updateUser_shouldReturnFalse_whenDaoReturnsFalse() {
        when(userDao.update(99L, "Имя", "mail@example.com", 25)).thenReturn(false);

        boolean result = userService.updateUser(99L, "Имя", "mail@example.com", 25);

        assertFalse(result);
        verify(userDao, times(1)).update(99L, "Имя", "mail@example.com", 25);
    }

    @Test
    @DisplayName("updateUser(): должен выбрасывать исключение при невалидном ID или полях")
    void updateUser_shouldThrowException_whenInputIsInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(0L, "Имя", "mail@example.com", 25));
        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(1L, "", "mail@example.com", 25));

        verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("deleteUser(): должен вызывать delete у DAO при валидном ID")
    void deleteUser_shouldCallDaoDelete_whenIdIsValid() {
        when(userDao.findById(10L)).thenReturn(Optional.of(new User("Удаляемый", "delete@example.com", 25)));
        when(userDao.delete(10L)).thenReturn(true);

        boolean result = userService.deleteUser(10L);

        assertTrue(result);
        verify(userDao, times(1)).delete(10L);
    }

    @Test
    @DisplayName("deleteUser(): должен выбрасывать исключение при неположительном ID")
    void deleteUser_shouldThrowException_whenIdIsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(-5L));

        verifyNoInteractions(userDao);
    }
}
