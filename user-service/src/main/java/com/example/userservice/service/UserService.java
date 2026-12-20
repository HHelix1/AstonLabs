package com.example.userservice.service;

import com.example.userservice.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Определяет контракт операций управления пользователями через слой DAO.
 * Интерфейс позволяет использовать сервис независимо от конкретной реализации.
 */
public interface UserService {
    /**
     * Проверяет данные, сохраняет нового пользователя и публикует событие о создании.
     *
     * @param name имя пользователя
     * @param email адрес электронной почты
     * @param age возраст пользователя
     * @return сохранённый пользователь с присвоенным идентификатором
     * @throws IllegalArgumentException если входные данные некорректны
     */
    User createUser(String name, String email, int age);

    /**
     * Ищет пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return {@link Optional} с пользователем либо пустое значение, если он не найден
     * @throws IllegalArgumentException если идентификатор неположительный
     */
    Optional<User> getUserById(long id);

    /**
     * Возвращает всех пользователей.
     *
     * @return список пользователей; пустой список, если записи отсутствуют
     */
    List<User> getAllUsers();

    /**
     * Обновляет данные пользователя.
     *
     * @param id идентификатор пользователя
     * @param name новое имя
     * @param email новый адрес электронной почты
     * @param age новый возраст
     * @return {@code true}, если пользователь был обновлён; иначе {@code false}
     * @throws IllegalArgumentException если идентификатор или данные некорректны
     */
    boolean updateUser(long id, String name, String email, int age);

    /**
     * Удаляет пользователя и публикует событие об удалении аккаунта.
     *
     * @param id идентификатор пользователя
     * @return {@code true}, если пользователь был удалён; иначе {@code false}
     * @throws IllegalArgumentException если идентификатор неположительный
     */
    boolean deleteUser(long id);

    /**
     * Проверяет корректность имени, адреса электронной почты и возраста.
     *
     * @param name имя пользователя
     * @param email адрес электронной почты
     * @param age возраст пользователя
     * @throws IllegalArgumentException если хотя бы одно значение не соответствует требованиям
     */
    void validate(String name, String email, int age);
}
