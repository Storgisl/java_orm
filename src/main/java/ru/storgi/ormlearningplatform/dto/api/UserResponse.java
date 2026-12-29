package ru.storgi.ormlearningplatform.dto.api;

import ru.storgi.ormlearningplatform.entity.enums.UserRole;

public record UserResponse(
        Long id,
        String name,
        String email,
        UserRole role
) {
}
