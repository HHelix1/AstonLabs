package com.example.notificationservice.messaging;

import com.example.notificationservice.event.UserEvent;
import com.example.notificationservice.service.EmailNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Получает события пользователей из Kafka и инициирует отправку уведомлений.
 */
@Component
public class UserEventKafkaListener {
    private static final Logger logger = LoggerFactory.getLogger(UserEventKafkaListener.class);
    private final EmailNotificationService emailNotificationService;

    /**
     * Создаёт обработчик Kafka-событий.
     *
     * @param emailNotificationService сервис отправки email-уведомлений
     */
    public UserEventKafkaListener(EmailNotificationService emailNotificationService) {
        this.emailNotificationService = emailNotificationService;
    }

    /**
     * Обрабатывает событие пользователя из настроенного Kafka-топика.
     *
     * @param event событие о создании или удалении аккаунта
     */
    @KafkaListener(
            id = "notification-user-events-listener",
            topics = "${app.kafka.user-events-topic:user-events}",
            groupId = "${spring.kafka.consumer.group-id:notification-service}"
    )
    public void handle(UserEvent event) {
        emailNotificationService.send(event.operation(), event.email());
        logger.info("Notification sent for operation {} to {}", event.operation(), event.email());
    }
}
