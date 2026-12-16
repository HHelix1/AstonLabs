package com.example.userservice.messaging;


public record UserEvent(UserOperation operation, String email) {
}
