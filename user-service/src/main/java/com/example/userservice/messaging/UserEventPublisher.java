package com.example.userservice.messaging;


public interface UserEventPublisher {

    void publish(UserEvent event);
}
