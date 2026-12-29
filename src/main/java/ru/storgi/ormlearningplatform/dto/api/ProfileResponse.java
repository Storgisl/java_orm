package ru.storgi.ormlearningplatform.dto.api;

public record ProfileResponse(
        Long id,
        Long userId,
        String bio,
        String avatarUrl,
        String phone
) {
}
