package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ModuleCreateRequest(
        @NotBlank String title,
        String description,
        @NotNull @PositiveOrZero Integer orderIndex
) {
}
