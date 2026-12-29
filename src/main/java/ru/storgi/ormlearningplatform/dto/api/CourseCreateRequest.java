package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseCreateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String description,
        @NotNull @Positive Integer durationHours,
        @NotNull @Positive Long categoryId,
        @NotNull @Positive Long teacherId
) {
}
