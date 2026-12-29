package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.CourseOutlineResponse;
import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CourseServiceIntegrationTest {
    @Autowired
    private CourseService courseService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createsCourseWithModuleAndLessonAndReadsItsOutline() {
        String suffix = UUID.randomUUID().toString();
        User teacher = userRepository.save(
                new User("Test Teacher", "teacher-" + suffix + "@example.test", UserRole.TEACHER));
        Category category = categoryRepository.save(
                new Category("Category " + suffix, "Integration test category"));

        Long courseId = courseService.createCourse(
                "JPA course " + suffix,
                "Course description",
                12,
                category.getId(),
                teacher.getId()
        );
        Long moduleId = courseService.addModule(courseId, "Introduction", "First module", 1);
        Long lessonId = courseService.addLesson(moduleId, "What is ORM?", "Lesson content", null, 1);

        assertNotNull(courseId);
        assertNotNull(moduleId);
        assertNotNull(lessonId);

        CourseOutlineResponse outline = courseService.getCourseOutline(courseId);
        assertEquals(courseId, outline.id());
        assertEquals(1, outline.modules().size());
        assertEquals("Introduction", outline.modules().getFirst().title());
        assertEquals(1, outline.modules().getFirst().lessons().size());
        assertEquals("What is ORM?", outline.modules().getFirst().lessons().getFirst().title());
    }

    @Test
    void refusesToAssignStudentAsCourseTeacher() {
        String suffix = UUID.randomUUID().toString();
        User student = userRepository.save(
                new User("Test Student", "student-" + suffix + "@example.test", UserRole.STUDENT));
        Category category = categoryRepository.save(
                new Category("Category " + suffix, "Integration test category"));

        assertThrows(IllegalArgumentException.class, () -> courseService.createCourse(
                "Invalid course",
                "Should not be created",
                4,
                category.getId(),
                student.getId()
        ));
    }

    @Test
    void updatesCourseFields() {
        String suffix = UUID.randomUUID().toString();
        User teacher = userRepository.save(
                new User("Test Teacher", "teacher-" + suffix + "@example.test", UserRole.TEACHER));
        Category category = categoryRepository.save(
                new Category("Category " + suffix, "Integration test category"));

        Long courseId = courseService.createCourse(
                "Old title", "Old description", 5, category.getId(), teacher.getId());

        courseService.updateCourse(courseId, "New title", "New description", 8);
        CourseOutlineResponse updated = courseService.getCourseOutline(courseId);

        assertEquals("New title", updated.title());
        assertEquals("New description", updated.description());
        assertEquals(8, updated.durationHours());
    }
}
