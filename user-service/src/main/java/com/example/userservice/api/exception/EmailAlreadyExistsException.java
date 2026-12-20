package com.example.userservice.api.exception;

/** Исключение, возникающее при попытке повторного использования email. */
public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Пользователь с email " + email + " уже существует");
    }
}
