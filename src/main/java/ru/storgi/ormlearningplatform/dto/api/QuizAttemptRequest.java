package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Map;
import java.util.Set;

public record QuizAttemptRequest(
        @NotNull @Positive Long studentId,
        @NotNull Map<@Positive Long, Set<@Positive Long>> answers
) {
}
