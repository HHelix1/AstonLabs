package com.example.userservice.api.exception;

/** Исключение, возникающее при отсутствии пользователя. */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super("Пользователь с ID " + id + " не найден");
    }
}
