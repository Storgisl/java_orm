package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseUpdateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String description,
        @Positive Integer durationHours
) {
}
