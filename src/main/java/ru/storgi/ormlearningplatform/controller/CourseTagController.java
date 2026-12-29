package ru.storgi.ormlearningplatform.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ru.storgi.ormlearningplatform.dto.api.TagResponse;
import ru.storgi.ormlearningplatform.service.CourseTagService;

@RestController
@RequestMapping("/api/courses/{courseId}/tags")
public class CourseTagController {

    private final CourseTagService courseTagService;

    public CourseTagController(CourseTagService courseTagService) {
        this.courseTagService = courseTagService;
    }

    @PutMapping("/{tagId}")
    public TagResponse addTag(
            @PathVariable Long courseId,
            @PathVariable Long tagId) {
        return courseTagService.addTag(courseId, tagId);
    }

    @DeleteMapping("/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTag(
            @PathVariable Long courseId,
            @PathVariable Long tagId) {
        courseTagService.removeTag(courseId, tagId);
    }

    @GetMapping
    public List<TagResponse> getCourseTags(@PathVariable Long courseId) {
        return courseTagService.getCourseTags(courseId);
    }
}
