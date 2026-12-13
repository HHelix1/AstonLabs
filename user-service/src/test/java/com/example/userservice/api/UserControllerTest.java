package com.example.userservice.api;

import com.example.userservice.entity.User;
import com.example.userservice.messaging.UserEventPublisher;
import com.example.userservice.messaging.UserOperation;
import com.example.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Интеграционные тесты REST API пользователей")
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private UserEventPublisher userEventPublisher;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }


    @Test
    @DisplayName("Swagger публикует OpenAPI-документацию")
    void openApiDocumentationIsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("User Service API"))
                .andExpect(jsonPath("$.paths['/api/users']").exists());
    }

    @Test
    @DisplayName("POST создает пользователя и возвращает DTO")
    void createUser() throws Exception {
        String body = "{\"name\":\"Иван Иванов\",\"email\":\"ivan@example.com\",\"age\":28}";

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name").value("Иван Иванов"))
                .andExpect(jsonPath("$.email").value("ivan@example.com"))
                .andExpect(jsonPath("$.age").value(28))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$._links.self.href", notNullValue()))
                .andExpect(jsonPath("$._links.users.href", notNullValue()))
                .andExpect(jsonPath("$._links.update.href", notNullValue()))
                .andExpect(jsonPath("$._links.delete.href", notNullValue()));

        verify(userEventPublisher).publish(argThat(event ->
                event.operation() == UserOperation.CREATED && event.email().equals("ivan@example.com")));
    }

    @Test
    @DisplayName("GET возвращает список DTO")
    void getAllUsers() throws Exception {
        userRepository.save(new User("Анна", "anna@example.com", 25));
        userRepository.save(new User("Петр", "petr@example.com", 31));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Анна"))
                .andExpect(jsonPath("$[1].name").value("Петр"));
    }

    @Test
    @DisplayName("GET по ID возвращает пользователя")
    void getUserById() throws Exception {
        User user = userRepository.save(new User("Ольга", "olga@example.com", 27));

        mockMvc.perform(get("/api/users/{id}", user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.name").value("Ольга"))
                .andExpect(jsonPath("$._links.self.href", notNullValue()))
                .andExpect(jsonPath("$._links.users.href", notNullValue()));
    }

    @Test
    @DisplayName("PUT обновляет пользователя")
    void updateUser() throws Exception {
        User user = userRepository.save(new User("Старое имя", "old@example.com", 20));
        String body = "{\"name\":\"Новое имя\",\"email\":\"new@example.com\",\"age\":21}";

        mockMvc.perform(put("/api/users/{id}", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Новое имя"))
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.age").value(21));
    }

    @Test
    @DisplayName("DELETE удаляет пользователя")
    void deleteUser() throws Exception {
        User user = userRepository.save(new User("Удалить", "delete@example.com", 33));

        mockMvc.perform(delete("/api/users/{id}", user.getId()))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.existsById(user.getId()));
        verify(userEventPublisher).publish(argThat(event ->
                event.operation() == UserOperation.DELETED && event.email().equals("delete@example.com")));
    }

    @Test
    @DisplayName("Некорректные данные возвращают 400")
    void validationError() throws Exception {
        String body = "{\"name\":\"\",\"email\":\"wrong-email\",\"age\":200}";

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name", notNullValue()))
                .andExpect(jsonPath("$.email", notNullValue()))
                .andExpect(jsonPath("$.age", notNullValue()));
    }

    @Test
    @DisplayName("Отсутствующий пользователь возвращает 404")
    void userNotFound() throws Exception {
        mockMvc.perform(get("/api/users/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", containsString("не найден")));
    }

    @Test
    @DisplayName("Дублирующийся email возвращает 409")
    void duplicateEmail() throws Exception {
        userRepository.save(new User("Первый", "same@example.com", 20));
        String body = "{\"name\":\"Второй\",\"email\":\"same@example.com\",\"age\":25}";

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }
}
