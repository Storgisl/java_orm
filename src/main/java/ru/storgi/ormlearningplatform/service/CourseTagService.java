package ru.storgi.ormlearningplatform.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.api.TagResponse;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.Tag;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.TagRepository;

@Service
@Transactional
public class CourseTagService {

    private final CourseRepository courseRepository;
    private final TagRepository tagRepository;

    public CourseTagService(
            CourseRepository courseRepository,
            TagRepository tagRepository) {
        this.courseRepository = courseRepository;
        this.tagRepository = tagRepository;
    }

    public TagResponse addTag(Long courseId, Long tagId) {
        Course course = requireCourse(courseId);
        Tag tag = requireTag(tagId);

        course.addTag(tag);
        courseRepository.save(course);

        return toResponse(tag);
    }

    public void removeTag(Long courseId, Long tagId) {
        Course course = requireCourse(courseId);
        Tag tag = requireTag(tagId);

        course.removeTag(tag);
        courseRepository.save(course);
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getCourseTags(Long courseId) {
        Course course = requireCourse(courseId);

        return course.getTags()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Course requireCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Курс с ID " + courseId + " не найден"));
    }

    private Tag requireTag(Long tagId) {
        return tagRepository.findById(tagId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Тег с ID " + tagId + " не найден"));
    }

    private TagResponse toResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }
}
