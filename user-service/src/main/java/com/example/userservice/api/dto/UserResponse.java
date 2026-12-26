package com.example.userservice.api.dto;

import org.springframework.hateoas.RepresentationModel;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Данные пользователя и HATEOAS-ссылки для навигации")
public class UserResponse extends RepresentationModel<UserResponse> {
    @Schema(description = "Уникальный идентификатор пользователя", example = "1")
    private final Long id;
    @Schema(description = "Имя пользователя", example = "Иван Иванов")
    private final String name;
    @Schema(description = "Адрес электронной почты", example = "ivan@example.com")
    private final String email;
    @Schema(description = "Возраст пользователя", example = "28")
    private final Integer age;
    @Schema(description = "Дата и время создания аккаунта", example = "2026-12-13T10:15:30")
    private final LocalDateTime createdAt;

    public UserResponse(Long id, String name, String email, Integer age, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public String getEmail() { return email; }

    public Integer getAge() { return age; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
