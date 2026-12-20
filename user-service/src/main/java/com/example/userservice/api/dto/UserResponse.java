package com.example.userservice.api.dto;

import org.springframework.hateoas.RepresentationModel;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * DTO ответа REST API, содержащее публичные данные пользователя и HATEOAS-ссылки.
 * Используется контроллером для возврата представления пользователя клиенту;
 * JPA-сущность напрямую из API не возвращается.
 */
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

    /**
     * Создаёт представление пользователя.
     *
     * @param id идентификатор пользователя
     * @param name имя пользователя
     * @param email адрес электронной почты
     * @param age возраст пользователя
     * @param createdAt дата и время создания аккаунта
     */
    public UserResponse(Long id, String name, String email, Integer age, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.createdAt = createdAt;
    }

    /** @return идентификатор пользователя */
    public Long getId() { return id; }
    /** @return имя пользователя */
    public String getName() { return name; }
    /** @return адрес электронной почты */
    public String getEmail() { return email; }
    /** @return возраст пользователя */
    public Integer getAge() { return age; }
    /** @return дата и время создания аккаунта */
    public LocalDateTime getCreatedAt() { return createdAt; }
}
