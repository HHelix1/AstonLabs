package com.example.userservice.messaging;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@EmbeddedKafka(
        partitions = 1,
        topics = "user-events",
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class UserEventPublisherIntegrationTest {
    @Autowired
    private UserEventPublisher userEventPublisher;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Test
    void publishesCreatedAndDeletedEventsToKafka() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafka.getBrokersAsString());
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "user-event-publisher-test");
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class);

        try (Consumer<String, byte[]> consumer = new KafkaConsumer<>(properties)) {
            embeddedKafka.consumeFromAnEmbeddedTopic(consumer, "user-events");

            List<UserEvent> expectedEvents = List.of(
                    new UserEvent(UserOperation.CREATED, "created@example.test"),
                    new UserEvent(UserOperation.DELETED, "deleted@example.test")
            );

            for (UserEvent expected : expectedEvents) {
                userEventPublisher.publish(expected);
                ConsumerRecords<String, byte[]> records = consumer.poll(Duration.ofSeconds(10));
                assertFalse(records.isEmpty());
                var record = records.iterator().next();
                String json = new String(record.value(), StandardCharsets.UTF_8);
                assertEquals(expected.email(), record.key());
                assertTrue(json.contains("\"operation\":\"" + expected.operation() + "\""));
                assertTrue(json.contains("\"email\":\"" + expected.email() + "\""));
            }
        }
    }
}
