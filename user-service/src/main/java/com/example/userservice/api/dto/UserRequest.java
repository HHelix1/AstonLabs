package com.example.userservice.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "Имя не должно быть пустым")
        @Size(max = 100, message = "Имя должно содержать не более 100 символов")
        String name,

        @NotBlank(message = "Email не должен быть пустым")
        @Email(message = "Укажите корректный email")
        @Size(max = 150, message = "Email должен содержать не более 150 символов")
        String email,

        @NotNull(message = "Возраст обязателен")
        @Min(value = 0, message = "Возраст не может быть меньше 0")
        @Max(value = 150, message = "Возраст не может быть больше 150")
        Integer age
) {
}
