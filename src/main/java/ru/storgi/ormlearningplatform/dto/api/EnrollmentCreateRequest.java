package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EnrollmentCreateRequest(
        @NotNull @Positive Long studentId
) {
}
