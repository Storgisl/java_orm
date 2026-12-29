package ru.storgi.ormlearningplatform.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record QuizResultResponse(
        Long id,
        Long quizId,
        String quizTitle,
        Long studentId,
        String studentName,
        BigDecimal score,
        Integer correctAnswers,
        Integer totalQuestions,
        Instant takenAt
) {
}
