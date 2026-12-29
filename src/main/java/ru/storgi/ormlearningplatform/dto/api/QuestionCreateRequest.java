package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import ru.storgi.ormlearningplatform.entity.enums.QuestionType;
import ru.storgi.ormlearningplatform.dto.AnswerOptionInput;

public record QuestionCreateRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank String questionText,
        @NotNull QuestionType type,
        @NotNull @PositiveOrZero Integer orderIndex,
        @NotNull @Valid List<AnswerOptionInput> options
) {
}
