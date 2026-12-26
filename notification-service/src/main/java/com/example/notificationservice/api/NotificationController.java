package com.example.notificationservice.api;

import com.example.notificationservice.api.dto.NotificationRequest;
import com.example.notificationservice.api.dto.NotificationResponse;
import com.example.notificationservice.service.EmailNotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final EmailNotificationService emailNotificationService;

    public NotificationController(EmailNotificationService emailNotificationService) {
        this.emailNotificationService = emailNotificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public NotificationResponse sendNotification(@Valid @RequestBody NotificationRequest request) {
        emailNotificationService.send(request.operation(), request.email());
        return new NotificationResponse("SENT", request.email(), request.operation());
    }
}
