package ru.storgi.ormlearningplatform.dto;

import java.util.List;

/** Read model for a course and its nested modules/lessons. */
public record CourseOutlineResponse(
        Long id,
        String title,
        String description,
        Integer durationHours,
        List<ModuleItem> modules
) {
    public record ModuleItem(
            Long id,
            String title,
            String description,
            Integer orderIndex,
            List<LessonItem> lessons
    ) {}

    public record LessonItem(
            Long id,
            String title,
            String content,
            String videoUrl,
            Integer orderIndex
    ) {}
}
