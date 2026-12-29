package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.Size;

public record ProfileRequest(
        String bio,
        @Size(max = 500) String avatarUrl,
        @Size(max = 30) String phone
) {
}
