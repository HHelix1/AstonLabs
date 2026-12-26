package com.example.notificationservice.api.dto;

import com.example.notificationservice.event.UserOperation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Запрос на непосредственную отправку уведомления по электронной почте.
 *
 * @param operation операция с аккаунтом, определяющая тему и текст письма
 * @param email адрес получателя уведомления; должен иметь корректный формат email
 */
public record NotificationRequest(
        @NotNull UserOperation operation,
        @NotBlank @Email String email
) {
}
