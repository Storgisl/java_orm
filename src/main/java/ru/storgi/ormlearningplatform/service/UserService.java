package ru.storgi.ormlearningplatform.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.dto.api.UserResponse;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(String name, String email, UserRole role) {
        ensureEmailAvailable(email, null);

        User user = new User(name, email, role);
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return toResponse(requireUser(id));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse updateUser(
            Long id, String name, String email, UserRole role) {

        User user = requireUser(id);
        ensureEmailAvailable(email, id);

        user.setName(name);
        user.setEmail(email);
        user.setRole(role);

        return toResponse(userRepository.save(user));
    }

    public void deleteUser(Long id) {
        userRepository.delete(requireUser(id));
    }

    private User requireUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Пользователь с ID " + id + " не найден"));
    }

    private void ensureEmailAvailable(String email, Long currentUserId) {
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentUserId)) {
                throw new IllegalStateException(
                        "Пользователь с email " + email + " уже существует");
            }
        });
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
