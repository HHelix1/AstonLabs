package com.example.notificationservice.event;

public record UserEvent(UserOperation operation, String email) {
}
