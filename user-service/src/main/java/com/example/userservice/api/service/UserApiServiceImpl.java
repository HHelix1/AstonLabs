package com.example.userservice.api.service;

import com.example.userservice.api.dto.UserRequest;
import com.example.userservice.api.exception.EmailAlreadyExistsException;
import com.example.userservice.api.exception.UserNotFoundException;
import com.example.userservice.api.dto.UserResponse;
import com.example.userservice.entity.User;
import com.example.userservice.messaging.UserEvent;
import com.example.userservice.messaging.UserEventPublisher;
import com.example.userservice.messaging.UserOperation;
import com.example.userservice.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserApiServiceImpl implements UserApiService {
    private final UserRepository userRepository;
    private final UserEventPublisher userEventPublisher;

    public UserApiServiceImpl(UserRepository userRepository, UserEventPublisher userEventPublisher) {
        this.userRepository = userRepository;
        this.userEventPublisher = userEventPublisher;
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public UserResponse createUser(UserRequest request) {
        String email = request.email().trim();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User(request.name().trim(), email, request.age());
        try {
            User saved = userRepository.saveAndFlush(user);
            userEventPublisher.publish(new UserEvent(UserOperation.CREATED, saved.getEmail()));
            return toResponse(saved);
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyExistsException(email);
        }
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        String email = request.email().trim();

        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        user.setName(request.name().trim());
        user.setEmail(email);
        user.setAge(request.age());

        try {
            return toResponse(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyExistsException(email);
        }
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        userRepository.delete(user);
        userEventPublisher.publish(new UserEvent(UserOperation.DELETED, user.getEmail()));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getCreatedAt()
        );
    }
}
