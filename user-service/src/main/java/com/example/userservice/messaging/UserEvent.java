package com.example.userservice.messaging;

/**
 * Событие о выполненной операции над аккаунтом пользователя для публикации в Kafka.
 *
 * @param operation тип операции
 * @param email адрес пользователя, к которому относится событие
 */
public record UserEvent(UserOperation operation, String email) {
}
