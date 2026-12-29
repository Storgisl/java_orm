package ru.storgi.ormlearningplatform.dto;

import ru.storgi.ormlearningplatform.entity.enums.EnrollmentStatus;

import java.time.Instant;

/** Read model for a student's enrollment in a course. */
public record EnrollmentResponse(
        Long id,
        Long studentId,
        String studentName,
        Long courseId,
        String courseTitle,
        EnrollmentStatus status,
        Instant enrolledAt
) {
}
