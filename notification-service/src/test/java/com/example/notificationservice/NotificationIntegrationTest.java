
package com.example.notificationservice;

import com.example.notificationservice.event.UserEvent;
import com.example.notificationservice.event.UserOperation;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import jakarta.mail.Message;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(
        partitions = 1,
        topics = "user-events",
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class NotificationIntegrationTest {

    private static final int SMTP_PORT = 3025;

    private static final GreenMail GREEN_MAIL = new GreenMail(
            new ServerSetup(SMTP_PORT, "127.0.0.1", ServerSetup.PROTOCOL_SMTP)
    );

    @BeforeAll
    static void startGreenMail() {
        GREEN_MAIL.start();
    }

    @AfterAll
    static void stopGreenMail() {
        GREEN_MAIL.stop();
    }

    @Autowired
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    @DynamicPropertySource
    static void configureMail(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", () -> "127.0.0.1");
        registry.add("spring.mail.port", () -> SMTP_PORT);
        registry.add("spring.mail.properties.mail.smtp.auth", () -> "false");
        registry.add("app.mail.from", () -> "no-reply@yoursite.local");
    }

    @Test
    void kafkaCreatedEventSendsAccountCreatedEmail() throws Exception {
        waitForKafkaListener();
        String email = "kafka-created@example.test";

        kafkaTemplate.send("user-events", email, new UserEvent(UserOperation.CREATED, email))
                .get(10, TimeUnit.SECONDS);

        assertEmailReceived(
                email,
                "Ваш аккаунт создан",
                "Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан."
        );
    }

    @Test
    void kafkaDeletedEventSendsAccountDeletedEmail() throws Exception {
        waitForKafkaListener();
        String email = "kafka-deleted@example.test";

        kafkaTemplate.send("user-events", email, new UserEvent(UserOperation.DELETED, email))
                .get(10, TimeUnit.SECONDS);

        assertEmailReceived(
                email,
                "Аккаунт удалён",
                "Здравствуйте! Ваш аккаунт был удалён."
        );
    }

    @Test
    void apiSendsAccountCreatedEmail() throws Exception {
        String email = "api-created@example.test";
        String body = "{\"operation\":\"CREATED\",\"email\":\"" + email + "\"}";

        mockMvc.perform(post("/api/notifications")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted());

        assertEmailReceived(
                email,
                "Ваш аккаунт создан",
                "Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан."
        );
    }

    @Test
    void apiSendsAccountDeletedEmail() throws Exception {
        String email = "api-deleted@example.test";
        String body = "{\"operation\":\"DELETED\",\"email\":\"" + email + "\"}";

        mockMvc.perform(post("/api/notifications")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted());

        assertEmailReceived(
                email,
                "Аккаунт удалён",
                "Здравствуйте! Ваш аккаунт был удалён."
        );
    }

    private void waitForKafkaListener() {
        var listener = kafkaListenerEndpointRegistry.getListenerContainer(
                "notification-user-events-listener"
        );
        assertNotNull(listener);
        ContainerTestUtils.waitForAssignment(listener, 1);
    }

    private void assertEmailReceived(String recipient, String subject, String body) {
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            MimeMessage message = Arrays.stream(GREEN_MAIL.getReceivedMessages())
                    .filter(candidate -> hasRecipient(candidate, recipient))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(
                            "Email for " + recipient + " was not received"
                    ));

            assertEquals(subject, message.getSubject());
            assertEquals(body, String.valueOf(message.getContent()).trim());
        });
    }

    private boolean hasRecipient(MimeMessage message, String recipient) {
        try {
            return Arrays.stream(message.getRecipients(Message.RecipientType.TO))
                    .anyMatch(address -> recipient.equalsIgnoreCase(address.toString()));
        } catch (Exception exception) {
            return false;
        }
    }
}
