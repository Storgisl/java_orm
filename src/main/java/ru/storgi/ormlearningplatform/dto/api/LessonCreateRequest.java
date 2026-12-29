package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record LessonCreateRequest(
        @NotBlank String title,
        String content,
        String videoUrl,
        @NotNull @PositiveOrZero Integer orderIndex
) {
}
