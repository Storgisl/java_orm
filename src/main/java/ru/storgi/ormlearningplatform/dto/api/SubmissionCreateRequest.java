package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SubmissionCreateRequest(
        @NotNull @Positive Long studentId,
        @NotBlank String content
) {
}
