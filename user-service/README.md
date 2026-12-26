# User Service

Проект содержит REST API и консольный режим работы. Доступ к данным в обоих режимах реализован через Spring Data JPA и `JpaRepository`.

## Технологии

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Jakarta Validation
- PostgreSQL
- JUnit 5, Mockito, MockMvc
- H2 для тестов REST API
- Testcontainers для интеграционных тестов с PostgreSQL

## Структура

```text
src/main/java/com/example/userservice/
├── Main.java
├── UserServiceApplication.java
├── entity/
│   └── User.java
├── repository/
│   └── UserRepository.java
├── dao/
│   └── UserDao.java
├── service/
│   └── UserService.java
└── api/
    ├── controller/
    │   ├── UserController.java
    │   └── ApiExceptionHandler.java
    ├── dto/
    │   ├── UserRequest.java
    │   └── UserResponse.java
    └── service/
        └── UserApiService.java
```

`UserRepository` расширяет `JpaRepository<User, Long>` и является основным интерфейсом доступа к данным. `UserDao` сохранён как совместимый сервисный адаптер для консольного `UserService`, но больше не открывает Hibernate Session и не управляет транзакциями вручную: все операции выполняются через `UserRepository`.

Прямые вызовы Hibernate API, `SessionFactory`, `Session`, `Transaction`, отдельная конфигурация `HibernateUtil` и `hibernate.cfg.xml` удалены. Spring Data JPA использует JPA-провайдер, настраиваемый Spring Boot.

REST-контроллер принимает `UserRequest` и возвращает `UserResponse`. Entity напрямую из контроллера не возвращается.

## Настройка PostgreSQL

Создайте базу данных:

```sql
CREATE DATABASE user_service;
```

Настройки по умолчанию:

- URL: `jdbc:postgresql://localhost:5432/user_service`
- пользователь: `postgres`
- пароль: `postgres`

Их можно переопределить переменными окружения `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Запуск REST API

Из каталога проекта выполните:

```bash
mvn spring-boot:run
```

API будет доступно по адресу `http://localhost:8081`.

## REST API

| Метод | URL | Действие | Успешный статус |
|---|---|---|---|
| GET | `/api/users` | Получить всех пользователей | 200 |
| GET | `/api/users/{id}` | Получить пользователя по ID | 200 |
| POST | `/api/users` | Создать пользователя | 201 |
| PUT | `/api/users/{id}` | Обновить пользователя | 200 |
| DELETE | `/api/users/{id}` | Удалить пользователя | 204 |

Пример тела POST/PUT:

```json
{
  "name": "Иван Иванов",
  "email": "ivan@example.com",
  "age": 28
}
```

Коды ошибок:

- `400 Bad Request` — некорректные поля запроса;
- `404 Not Found` — пользователь не найден;
- `409 Conflict` — email уже используется.

## Консольный режим

Для запуска консольного меню:

```bash
mvn exec:java
```

Консольный режим также получает `UserService` из Spring-контекста и использует тот же `UserRepository`.

## Тестирование

Тесты REST API используют MockMvc и H2, поэтому Docker для них не требуется:

```bash
mvn -Dtest=UserControllerTest test
```

Юнит-тесты сервиса:

```bash
mvn -Dtest=UserServiceTest test
```

Интеграционные тесты доступа к данным используют Testcontainers и требуют работающий Docker:

```bash
mvn -Dtest=UserDaoIntegrationTest test
```

Полный запуск всех тестов:

```bash
mvn clean verify
```


## Kafka-события пользователей

При создании или удалении пользователя REST API и консольный сервис публикуют JSON-событие в Kafka topic `user-events`. Формат сообщения:

```json
{
  "operation": "CREATED",
  "email": "ivan@example.com"
}
```

Для удаления значение `operation` равно `DELETED`. Обновление пользователя событие не создаёт. Kafka broker по умолчанию ожидается на `localhost:9092`; адрес можно изменить через `KAFKA_BOOTSTRAP_SERVERS`. Имя topic можно изменить через `USER_EVENTS_TOPIC`.


## Swagger / OpenAPI

После запуска `user-service` документация API доступна по адресам:

- Swagger UI: `http://localhost:8081/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

В Swagger UI можно просматривать методы API, параметры и модели запросов, а также выполнять HTTP-запросы через кнопку **Try it out**.

## HATEOAS

Ответы с данными пользователя содержат поле `_links`. В нём доступны ссылки:

- `self` — получение текущего пользователя;
- `users` — переход к списку пользователей;
- `update` — обновление пользователя;
- `delete` — удаление пользователя.

Список пользователей сохраняет прежний формат JSON-массива, при этом каждый элемент содержит собственные навигационные ссылки.
