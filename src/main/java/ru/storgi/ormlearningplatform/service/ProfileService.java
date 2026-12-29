package ru.storgi.ormlearningplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.api.ProfileResponse;
import ru.storgi.ormlearningplatform.entity.Profile;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.ProfileRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

@Service
@Transactional
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileService(
            ProfileRepository profileRepository,
            UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public ProfileResponse createProfile(
            Long userId, String bio, String avatarUrl, String phone) {

        User user = requireUser(userId);

        if (profileRepository.findByUserId(userId).isPresent()) {
            throw new IllegalStateException(
                    "У пользователя с ID " + userId + " уже есть профиль");
        }

        Profile profile = new Profile(user, bio, avatarUrl, phone);
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Long userId) {
        return toResponse(requireProfile(userId));
    }

    public ProfileResponse updateProfile(
            Long userId, String bio, String avatarUrl, String phone) {

        Profile profile = requireProfile(userId);

        profile.setBio(bio);
        profile.setAvatarUrl(avatarUrl);
        profile.setPhone(phone);

        return toResponse(profileRepository.save(profile));
    }

    public void deleteProfile(Long userId) {
        Profile profile = requireProfile(userId);
        User user = profile.getUser();

        user.setProfile(null);
        profileRepository.delete(profile);
        profileRepository.flush();
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Пользователь с ID " + userId + " не найден"));
    }

    private Profile requireProfile(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Профиль пользователя с ID " + userId + " не найден"));
    }

    private ProfileResponse toResponse(Profile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getBio(),
                profile.getAvatarUrl(),
                profile.getPhone()
        );
    }
}
