package com.example.userservice.service;

import com.example.userservice.dao.UserDao;
import com.example.userservice.entity.User;
import com.example.userservice.messaging.UserEvent;
import com.example.userservice.messaging.UserEventPublisher;
import com.example.userservice.messaging.UserOperation;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Реализует операции управления пользователями через DAO.
 * После успешного создания или удаления пользователя передаёт соответствующее событие
 * компоненту публикации сообщений.
 */
@Service
public class UserServiceImpl implements UserService {
    private final UserDao userDao;
    private final UserEventPublisher userEventPublisher;

    /**
     * Создаёт сервис управления пользователями.
     *
     * @param userDao компонент доступа к данным пользователей
     * @param userEventPublisher компонент публикации событий пользователей
     */
    public UserServiceImpl(UserDao userDao, UserEventPublisher userEventPublisher) {
        this.userDao = userDao;
        this.userEventPublisher = userEventPublisher;
    }

    /** {@inheritDoc} */
    @Override
    public User createUser(String name, String email, int age) {
        validate(name, email, age);
        User user = new User(name.trim(), email.trim(), age);
        User created = userDao.create(user);
        userEventPublisher.publish(new UserEvent(UserOperation.CREATED, created.getEmail()));
        return created;
    }

    /** {@inheritDoc} */
    @Override
    public Optional<User> getUserById(long id) {
        validateId(id);
        return userDao.findById(id);
    }

    /** {@inheritDoc} */
    @Override
    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    /** {@inheritDoc} */
    @Override
    public boolean updateUser(long id, String name, String email, int age) {
        validateId(id);
        validate(name, email, age);
        return userDao.update(id, name.trim(), email.trim(), age);
    }

    /** {@inheritDoc} */
    @Override
    public boolean deleteUser(long id) {
        validateId(id);
        Optional<User> user = userDao.findById(id);
        if (user.isEmpty()) {
            return false;
        }
        boolean deleted = userDao.delete(id);
        if (deleted) {
            userEventPublisher.publish(new UserEvent(UserOperation.DELETED, user.get().getEmail()));
        }
        return deleted;
    }

    /**
     * Проверяет, что идентификатор пользователя является положительным.
     *
     * @param id проверяемый идентификатор
     * @throws IllegalArgumentException если идентификатор меньше или равен нулю
     */
    private void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID пользователя должен быть положительным числом");
        }
    }

    /** {@inheritDoc} */
    @Override
    public void validate(String name, String email, int age) {
        if (name == null || name.isBlank() || name.trim().length() > 100) {
            throw new IllegalArgumentException("имя не должно быть пустым и должно содержать не более 100 символов");
        }
        String trimmedEmail = email == null ? "" : email.trim();
        if (trimmedEmail.isBlank() || trimmedEmail.length() > 150 || !trimmedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("укажите корректный email (до 150 символов)");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("возраст должен быть в диапазоне от 0 до 150");
        }
    }
}
