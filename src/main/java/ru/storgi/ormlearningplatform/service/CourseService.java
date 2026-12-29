package ru.storgi.ormlearningplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.CourseOutlineResponse;
import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.CourseModule;
import ru.storgi.ormlearningplatform.entity.Lesson;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;
import ru.storgi.ormlearningplatform.repository.CourseModuleRepository;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.LessonRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.util.List;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final CourseModuleRepository courseModuleRepository;
    private final LessonRepository lessonRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CourseService(
            CourseRepository courseRepository,
            CourseModuleRepository courseModuleRepository,
            LessonRepository lessonRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository
    ) {
        this.courseRepository = courseRepository;
        this.courseModuleRepository = courseModuleRepository;
        this.lessonRepository = lessonRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Long createCourse(
            String title,
            String description,
            Integer durationHours,
            Long categoryId,
            Long teacherId
    ) {
        requireText(title, "Название курса");
        requirePositive(durationHours, "Продолжительность курса");

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Категория с ID " + categoryId + " не найдена"));
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Пользователь с ID " + teacherId + " не найден"));

        if (teacher.getRole() != UserRole.TEACHER) {
            throw new IllegalArgumentException("Создавать курсы может только пользователь с ролью TEACHER");
        }

        Course course = new Course(title, description, durationHours, category, teacher);
        return courseRepository.save(course).getId();
    }

    @Transactional
    public Long addModule(Long courseId, String title, String description, Integer orderIndex) {
        requireText(title, "Название модуля");
        requirePositive(orderIndex, "Порядковый номер модуля");

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Курс с ID " + courseId + " не найден"));

        CourseModule module = new CourseModule(title, description, orderIndex);
        course.addModule(module);
        return courseModuleRepository.save(module).getId();
    }

    @Transactional
    public Long addLesson(
            Long moduleId,
            String title,
            String content,
            String videoUrl,
            Integer orderIndex
    ) {
        requireText(title, "Название урока");
        requirePositive(orderIndex, "Порядковый номер урока");

        CourseModule module = courseModuleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Модуль с ID " + moduleId + " не найден"));

        Lesson lesson = new Lesson(title, content, videoUrl, orderIndex);
        module.addLesson(lesson);
        return lessonRepository.save(lesson).getId();
    }

    @Transactional
    public void updateCourse(
            Long courseId,
            String title,
            String description,
            Integer durationHours
    ) {
        requireText(title, "Название курса");
        requirePositive(durationHours, "Продолжительность курса");

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Курс с ID " + courseId + " не найден"));
        course.setTitle(title);
        course.setDescription(description);
        course.setDurationHours(durationHours);
    }

    /**
     * Maps lazy relations to a DTO while the persistence context is open.
     * The returned DTO contains no Hibernate proxies.
     */
    @Transactional(readOnly = true)
    public CourseOutlineResponse getCourseOutline(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Курс с ID " + courseId + " не найден"));

        List<CourseOutlineResponse.ModuleItem> modules = course.getModules().stream()
                .map(module -> new CourseOutlineResponse.ModuleItem(
                        module.getId(),
                        module.getTitle(),
                        module.getDescription(),
                        module.getOrderIndex(),
                        module.getLessons().stream()
                                .map(lesson -> new CourseOutlineResponse.LessonItem(
                                        lesson.getId(),
                                        lesson.getTitle(),
                                        lesson.getContent(),
                                        lesson.getVideoUrl(),
                                        lesson.getOrderIndex()
                                ))
                                .toList()
                ))
                .toList();

        return new CourseOutlineResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getDurationHours(),
                modules
        );
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не должно быть пустым");
        }
    }

    private static void requirePositive(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(fieldName + " должно быть положительным числом");
        }
    }
}
