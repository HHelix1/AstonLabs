package com.example.userservice.service;

import com.example.userservice.dao.UserDao;
import com.example.userservice.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User createUser(String name, String email, int age) {
        validate(name, email, age);
        User user = new User(name.trim(), email.trim(), age);
        return userDao.create(user);
    }

    public Optional<User> getUserById(long id) {
        validateId(id);
        return userDao.findById(id);
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public boolean updateUser(long id, String name, String email, int age) {
        validateId(id);
        validate(name, email, age);
        return userDao.update(id, name.trim(), email.trim(), age);
    }

    public boolean deleteUser(long id) {
        validateId(id);
        return userDao.delete(id);
    }

    private void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID пользователя должен быть положительным числом");
        }
    }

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
