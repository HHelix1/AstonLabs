package com.example.userservice.api.service;

import com.example.userservice.api.dto.UserRequest;
import com.example.userservice.api.dto.UserResponse;
import com.example.userservice.api.exception.EmailAlreadyExistsException;
import com.example.userservice.api.exception.UserNotFoundException;

import java.util.List;


public interface UserApiService {

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse createUser(UserRequest request);

    UserResponse updateUser(Long id, UserRequest request);

    void deleteUser(Long id);
}
