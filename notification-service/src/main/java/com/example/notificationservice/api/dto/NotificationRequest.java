package com.example.notificationservice.api.dto;

import com.example.notificationservice.event.UserOperation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationRequest(
        @NotNull UserOperation operation,
        @NotBlank @Email String email
) {
}
