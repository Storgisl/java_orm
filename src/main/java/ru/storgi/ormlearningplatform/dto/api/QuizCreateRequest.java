package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record QuizCreateRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank String title,
        String description,
        @NotNull @PositiveOrZero Integer timeLimitSeconds
) {
}
