package com.example.userservice.api.service;

import com.example.userservice.api.dto.UserRequest;
import com.example.userservice.api.dto.UserResponse;
import com.example.userservice.api.exception.EmailAlreadyExistsException;
import com.example.userservice.api.exception.UserNotFoundException;

import java.util.List;

/**
 * Определяет прикладные операции REST API для управления пользователями.
 * Контракт отделяет контроллер от реализации бизнес-логики и доступа к данным.
 */
public interface UserApiService {
    /**
     * Возвращает всех пользователей в порядке возрастания идентификатора.
     *
     * @return список DTO пользователей; пустой список, если пользователи отсутствуют
     */
    List<UserResponse> getAllUsers();

    /**
     * Возвращает пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return DTO найденного пользователя
     * @throws UserNotFoundException если пользователь с указанным идентификатором отсутствует
     */
    UserResponse getUserById(Long id);

    /**
     * Создаёт пользователя и публикует событие о создании аккаунта.
     *
     * @param request проверенные входные данные нового пользователя
     * @return DTO созданного пользователя
     * @throws EmailAlreadyExistsException если email уже используется другим пользователем
     */
    UserResponse createUser(UserRequest request);

    /**
     * Обновляет данные существующего пользователя.
     *
     * @param id идентификатор обновляемого пользователя
     * @param request новые данные пользователя
     * @return DTO пользователя с обновлёнными данными
     * @throws UserNotFoundException если пользователь с указанным идентификатором отсутствует
     * @throws EmailAlreadyExistsException если email уже используется другим пользователем
     */
    UserResponse updateUser(Long id, UserRequest request);

    /**
     * Удаляет пользователя и публикует событие об удалении аккаунта.
     *
     * @param id идентификатор удаляемого пользователя
     * @throws UserNotFoundException если пользователь с указанным идентификатором отсутствует
     */
    void deleteUser(Long id);
}
