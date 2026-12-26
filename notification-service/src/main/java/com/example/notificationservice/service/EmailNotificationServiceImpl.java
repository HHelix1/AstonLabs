package com.example.notificationservice.service;

import com.example.notificationservice.event.UserOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Реализация отправки email-уведомлений через Spring JavaMailSender.
 */
@Service
public class EmailNotificationServiceImpl implements EmailNotificationService {
    private final JavaMailSender mailSender;
    private final String from;

    /**
     * Создаёт реализацию сервиса отправки писем.
     *
     * @param mailSender компонент Spring для отправки email
     * @param from адрес отправителя, заданный в конфигурации приложения
     */
    public EmailNotificationServiceImpl(
            JavaMailSender mailSender,
            @Value("${app.mail.from:no-reply@yoursite.local}") String from
    ) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /** {@inheritDoc} */
    @Override
    public void send(UserOperation operation, String email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);

        if (operation == UserOperation.CREATED) {
            message.setSubject("Ваш аккаунт создан");
            message.setText("Здравствуйте! Ваш аккаунт на сайте был успешно создан.");
        } else if (operation == UserOperation.DELETED) {
            message.setSubject("Аккаунт удалён");
            message.setText("Здравствуйте! Ваш аккаунт был удалён.");
        } else {
            throw new IllegalArgumentException("Неподдерживаемая операция пользователя");
        }

        mailSender.send(message);
    }
}
