package com.example.userservice.messaging;

/**
 * Типы операций с аккаунтом, о которых user-service уведомляет другие сервисы.
 */
public enum UserOperation {
    /** Пользователь успешно создан. */
    CREATED,
    /** Пользователь удалён. */
    DELETED
}
