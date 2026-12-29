package ru.storgi.ormlearningplatform.dto;

import ru.storgi.ormlearningplatform.entity.enums.SubmissionStatus;

import java.math.BigDecimal;
import java.time.Instant;

/** Read model for a submitted assignment. */
public record SubmissionResponse(
        Long id,
        Long assignmentId,
        String assignmentTitle,
        Long studentId,
        String studentName,
        String content,
        Instant submittedAt,
        BigDecimal score,
        BigDecimal maxScore,
        String feedback,
        SubmissionStatus status
) {
}
