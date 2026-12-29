package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.api.UserResponse;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createsAndRetrievesUser() {
        String email = uniqueEmail();

        UserResponse created = userService.createUser(
                "Test User", email, UserRole.STUDENT);

        assertNotNull(created.id());
        assertEquals("Test User", created.name());
        assertEquals(email, created.email());
        assertEquals(UserRole.STUDENT, created.role());

        UserResponse retrieved = userService.getUser(created.id());

        assertEquals(created.id(), retrieved.id());
        assertEquals(email, retrieved.email());
        assertTrue(userRepository.existsById(created.id()));
    }

    @Test
    void returnsAllUsers() {
        String email = uniqueEmail();

        UserResponse created = userService.createUser(
                "List Test User", email, UserRole.TEACHER);

        assertTrue(userService.getAllUsers().stream()
                .anyMatch(user -> user.id().equals(created.id())));
    }

    @Test
    void updatesUserFields() {
        String email = uniqueEmail();

        UserResponse created = userService.createUser(
                "Old Name", email, UserRole.STUDENT);

        UserResponse updated = userService.updateUser(
                created.id(),
                "New Name",
                email,
                UserRole.TEACHER
        );

        assertEquals("New Name", updated.name());
        assertEquals(email, updated.email());
        assertEquals(UserRole.TEACHER, updated.role());

        User saved = userRepository.findById(created.id()).orElseThrow();

        assertEquals("New Name", saved.getName());
        assertEquals(UserRole.TEACHER, saved.getRole());
    }

    @Test
    void rejectsDuplicateEmail() {
        String email = uniqueEmail();

        userService.createUser("First User", email, UserRole.STUDENT);

        assertThrows(IllegalStateException.class, () ->
                userService.createUser("Second User", email, UserRole.TEACHER));
    }

    @Test
    void deletesUser() {
        UserResponse created = userService.createUser(
                "Delete User", uniqueEmail(), UserRole.STUDENT);

        userService.deleteUser(created.id());

        assertFalse(userRepository.existsById(created.id()));
        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUser(created.id()));
    }

    @Test
    void reportsMissingUser() {
        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUser(-999L));
    }

    private String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.test";
    }
}
