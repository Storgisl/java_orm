package ru.storgi.ormlearningplatform.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.storgi.ormlearningplatform.dto.CourseOutlineResponse;
import ru.storgi.ormlearningplatform.dto.api.*;
import ru.storgi.ormlearningplatform.service.CourseService;

@RestController
@RequestMapping("/api")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse createCourse(@Valid @RequestBody CourseCreateRequest request) {
        return new ApiIdResponse(courseService.createCourse(
                request.title(), request.description(), request.durationHours(),
                request.categoryId(), request.teacherId()));
    }

    @GetMapping("/courses/{courseId}")
    public CourseOutlineResponse getCourse(@PathVariable Long courseId) {
        return courseService.getCourseOutline(courseId);
    }

    @PutMapping("/courses/{courseId}")
    public CourseOutlineResponse updateCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseUpdateRequest request) {
        courseService.updateCourse(courseId, request.title(),
                request.description(), request.durationHours());
        return courseService.getCourseOutline(courseId);
    }

    @PostMapping("/courses/{courseId}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse addModule(
            @PathVariable Long courseId,
            @Valid @RequestBody ModuleCreateRequest request) {
        return new ApiIdResponse(courseService.addModule(courseId,
                request.title(), request.description(), request.orderIndex()));
    }

    @PostMapping("/modules/{moduleId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse addLesson(
            @PathVariable Long moduleId,
            @Valid @RequestBody LessonCreateRequest request) {
        return new ApiIdResponse(courseService.addLesson(moduleId,
                request.title(), request.content(), request.videoUrl(), request.orderIndex()));
    }
}
