# Notification Service

`notification-service` получает события пользователя из Kafka и отправляет email через SMTP. Также сервис предоставляет REST API для отправки такого же уведомления напрямую.

## Технологии

- Java 17
- Spring Boot
- Spring Web
- Spring for Apache Kafka
- Spring Boot Mail / Jakarta Mail
- Jakarta Validation
- JUnit 5, Spring Kafka Test, EmbeddedKafka
- GreenMail для интеграционных SMTP-тестов

## Kafka-событие

Topic: `user-events`

Формат JSON:

```json
{
  "operation": "CREATED",
  "email": "user@example.com"
}
```

Допустимые операции:
- `CREATED` — отправить текст `Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан.`
- `DELETED` — отправить текст `Здравствуйте! Ваш аккаунт был удалён.`

## SMTP для локального запуска

По умолчанию сервис отправляет письма на локальный SMTP Mailpit:

- SMTP host: `localhost`
- SMTP port: `1025`
- Web UI: `http://localhost:8025`

Mailpit перехватывает сообщения и не отправляет их реальным адресатам. Для реальной отправки задайте SMTP host, port, username, password и `MAIL_FROM` реального почтового провайдера через переменные окружения.

## REST API

`POST http://localhost:8082/api/notifications`

Создание аккаунта:

```json
{
  "operation": "CREATED",
  "email": "user@example.com"
}
```

Удаление аккаунта:

```json
{
  "operation": "DELETED",
  "email": "user@example.com"
}
```

Успешный ответ: HTTP `202 Accepted`.

## Запуск

Из корневого каталога общего проекта сначала запустите инфраструктуру:

```bash
docker compose up -d
```

Затем в отдельных терминалах запустите `user-service` и `notification-service`:

```bash
cd user-service-tested/user-service/user-service
mvn spring-boot:run
```

```bash
cd notification-service
mvn spring-boot:run
```

После создания или удаления пользователя через `user-service` уведомление будет отправлено через Kafka. Ручная отправка выполняется через `POST /api/notifications`.

## Тесты

Из каталога `notification-service`:

```bash
mvn clean test
```

`NotificationIntegrationTest` запускает встроенный Kafka broker и GreenMail SMTP server, проверяет доставку email при событиях Kafka для обеих операций и проверяет оба варианта REST API. Для этих тестов внешний Kafka, SMTP-сервер и Docker не требуются.

Из каталога `user-service-tested/user-service/user-service`:

```bash
mvn -Dtest=UserControllerTest,UserServiceTest test
```

Полный набор тестов user-service также включает Testcontainers и требует работающий Docker:

```bash
mvn clean verify
```
