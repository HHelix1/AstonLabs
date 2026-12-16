package com.example.notificationservice.event;

/**
 * Событие о действии пользователя, передаваемое между микросервисами через Kafka.
 *
 * @param operation тип выполненной операции
 * @param email email пользователя, к которому относится событие
 */
public record UserEvent(UserOperation operation, String email) {
}
