package com.example.notificationservice.service;

import com.example.notificationservice.event.UserOperation;

/**
 * Определяет контракт отправки email-уведомлений о действиях с аккаунтом.
 * Не является Spring-компонентом: контейнер регистрирует класс реализации.
 */
public interface EmailNotificationService {
    /**
     * Отправляет уведомление о создании или удалении аккаунта.
     *
     * @param operation операция с аккаунтом
     * @param email адрес получателя
     */
    void send(UserOperation operation, String email);
}
