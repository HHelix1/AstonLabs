package com.example.userservice.service;

import com.example.userservice.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User createUser(String name, String email, int age);

    Optional<User> getUserById(long id);

    List<User> getAllUsers();

    boolean updateUser(long id, String name, String email, int age);

    boolean deleteUser(long id);

    void validate(String name, String email, int age);
}
