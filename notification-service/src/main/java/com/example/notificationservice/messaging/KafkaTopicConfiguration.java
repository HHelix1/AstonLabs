package com.example.notificationservice.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Конфигурация Kafka-топика, из которого сервис получает события пользователей.
 */
@Configuration
public class KafkaTopicConfiguration {
    /**
     * Создаёт топик для событий создания и удаления пользователей.
     *
     * @param topic имя топика из настроек приложения
     * @return описание создаваемого Kafka-топика
     */
    @Bean
    public NewTopic userEventsTopic(@Value("${app.kafka.user-events-topic:user-events}") String topic) {
        return TopicBuilder.name(topic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
