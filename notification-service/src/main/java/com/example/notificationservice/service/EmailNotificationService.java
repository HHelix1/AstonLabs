package com.example.notificationservice.service;

import com.example.notificationservice.event.UserOperation;


public interface EmailNotificationService {

    void send(UserOperation operation, String email);
}
