package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.api.ProfileResponse;
import ru.storgi.ormlearningplatform.entity.Profile;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.ProfileRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProfileServiceIntegrationTest {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Test
    void createsProfileAndConnectsItToUser() {
        User user = createUser();

        ProfileResponse created = profileService.createProfile(
                user.getId(),
                "Java developer",
                "https://example.test/avatar.png",
                "+48123456789"
        );

        assertNotNull(created.id());
        assertEquals(user.getId(), created.userId());
        assertEquals("Java developer", created.bio());

        Profile saved = profileRepository.findByUserId(user.getId())
                .orElseThrow();

        assertEquals(created.id(), saved.getId());
        assertEquals(user.getId(), saved.getUser().getId());
    }

    @Test
    void retrievesProfileByUserId() {
        User user = createUser();

        ProfileResponse created = profileService.createProfile(
                user.getId(), "Test bio", null, null);

        ProfileResponse retrieved = profileService.getProfile(user.getId());

        assertEquals(created.id(), retrieved.id());
        assertEquals("Test bio", retrieved.bio());
    }

    @Test
    void updatesProfileFields() {
        User user = createUser();

        profileService.createProfile(
                user.getId(), "Old bio", null, null);

        ProfileResponse updated = profileService.updateProfile(
                user.getId(),
                "New bio",
                "https://example.test/new-avatar.png",
                "+48111111111"
        );

        assertEquals("New bio", updated.bio());
        assertEquals("https://example.test/new-avatar.png", updated.avatarUrl());
        assertEquals("+48111111111", updated.phone());

        Profile saved = profileRepository.findByUserId(user.getId())
                .orElseThrow();

        assertEquals("New bio", saved.getBio());
    }

    @Test
    void rejectsSecondProfileForSameUser() {
        User user = createUser();

        profileService.createProfile(user.getId(), "First profile", null, null);

        assertThrows(IllegalStateException.class, () ->
                profileService.createProfile(
                        user.getId(), "Second profile", null, null));

        assertEquals(1, profileRepository.findByUserId(user.getId()).stream().count());
    }

    @Test
    void deletesProfileWithoutDeletingUser() {
        User user = createUser();

        profileService.createProfile(user.getId(), "Test bio", null, null);

        profileService.deleteProfile(user.getId());

        assertTrue(userRepository.existsById(user.getId()));
        assertTrue(profileRepository.findByUserId(user.getId()).isEmpty());
    }

    @Test
    void reportsMissingProfile() {
        assertThrows(ResourceNotFoundException.class,
                () -> profileService.getProfile(-999L));
    }

    @Test
    void refusesToCreateProfileForMissingUser() {
        assertThrows(ResourceNotFoundException.class, () ->
                profileService.createProfile(-999L, "Bio", null, null));
    }

    private User createUser() {
        String suffix = UUID.randomUUID().toString();

        return userRepository.save(new User(
                "Profile User " + suffix,
                "profile-" + suffix + "@example.test",
                UserRole.STUDENT
        ));
    }
}
