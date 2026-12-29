package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record GradeSubmissionRequest(
        @NotNull @Positive Long teacherId,
        @NotNull @DecimalMin("0.00") BigDecimal score,
        String feedback
) {
}
