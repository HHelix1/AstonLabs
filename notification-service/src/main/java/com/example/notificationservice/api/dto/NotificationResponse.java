package com.example.notificationservice.api.dto;

import com.example.notificationservice.event.UserOperation;

public record NotificationResponse(String status, String email, UserOperation operation) {
}
