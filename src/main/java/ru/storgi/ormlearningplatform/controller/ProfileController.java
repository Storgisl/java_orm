package ru.storgi.ormlearningplatform.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ru.storgi.ormlearningplatform.dto.api.ProfileRequest;
import ru.storgi.ormlearningplatform.dto.api.ProfileResponse;
import ru.storgi.ormlearningplatform.service.ProfileService;

@RestController
@RequestMapping("/api/users/{userId}/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse createProfile(
            @PathVariable Long userId,
            @Valid @RequestBody ProfileRequest request) {
        return profileService.createProfile(
                userId, request.bio(), request.avatarUrl(), request.phone());
    }

    @GetMapping
    public ProfileResponse getProfile(@PathVariable Long userId) {
        return profileService.getProfile(userId);
    }

    @PutMapping
    public ProfileResponse updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody ProfileRequest request) {
        return profileService.updateProfile(
                userId, request.bio(), request.avatarUrl(), request.phone());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable Long userId) {
        profileService.deleteProfile(userId);
    }
}
