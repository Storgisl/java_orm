package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

public record AssignmentCreateRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank String title,
        String description,
        Instant dueAt,
        @NotNull @DecimalMin("0.01") BigDecimal maxScore
) {
}
