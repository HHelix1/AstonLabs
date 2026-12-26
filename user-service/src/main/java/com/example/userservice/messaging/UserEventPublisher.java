package com.example.userservice.messaging;

/**
 * Контракт публикации событий о действиях с пользовательскими аккаунтами.
 */
public interface UserEventPublisher {
    /**
     * Публикует событие о создании или удалении пользователя.
     *
     * @param event событие, содержащее тип операции и email пользователя
     */
    void publish(UserEvent event);
}
