package ru.storgi.ormlearningplatform.dto;

import ru.storgi.ormlearningplatform.entity.enums.QuestionType;

import java.util.List;

/**
 * Student-facing quiz question.
 * Correctness flags are deliberately excluded from this response.
 */
public record QuizQuestionResponse(
        Long id,
        String text,
        QuestionType type,
        Integer orderIndex,
        List<AnswerOptionResponse> options
) {
    public record AnswerOptionResponse(
            Long id,
            String text,
            Integer orderIndex
    ) {
    }
}
