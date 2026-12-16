package com.example.userservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;


@Component
public class KafkaUserEventPublisher implements UserEventPublisher {
    private static final Logger logger = LoggerFactory.getLogger(KafkaUserEventPublisher.class);

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private final String topic;


    public KafkaUserEventPublisher(
            KafkaTemplate<String, UserEvent> kafkaTemplate,
            @Value("${app.kafka.user-events-topic:user-events}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }


    @Override
    public void publish(UserEvent event) {
        Runnable send = () -> kafkaTemplate.send(topic, event.email(), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        logger.error("Failed to publish user event {} for {}", event.operation(), event.email(), exception);
                    } else {
                        logger.info("Published user event {} for {}", event.operation(), event.email());
                    }
                });

        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send.run();
                }
            });
        } else {
            send.run();
        }
    }
}
