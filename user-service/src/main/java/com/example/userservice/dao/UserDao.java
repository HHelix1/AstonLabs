package com.example.userservice.dao;

import com.example.userservice.entity.User;
import com.example.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class UserDao {
    private static final Logger logger = LoggerFactory.getLogger(UserDao.class);
    private final UserRepository userRepository;

    public UserDao(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User create(User user) {
        try {
            User saved = userRepository.saveAndFlush(user);
            logger.info("Created user with id={}", saved.getId());
            return saved;
        } catch (DataIntegrityViolationException exception) {
            throw new DataAccessException("Нарушено ограничение базы данных: " + exception.getMostSpecificCause().getMessage(), exception);
        }
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByIdAsc();
    }

    public boolean update(long id, String name, String email, int age) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return false;
        }

        user.setName(name);
        user.setEmail(email);
        user.setAge(age);

        try {
            userRepository.saveAndFlush(user);
            logger.info("Updated user with id={}", id);
            return true;
        } catch (DataIntegrityViolationException exception) {
            throw new DataAccessException("Нарушено ограничение базы данных: " + exception.getMostSpecificCause().getMessage(), exception);
        }
    }

    public boolean delete(long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return false;
        }

        userRepository.delete(optionalUser.get());
        logger.info("Deleted user with id={}", id);
        return true;
    }

    public static class DataAccessException extends RuntimeException {
        public DataAccessException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
