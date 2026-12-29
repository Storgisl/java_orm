package ru.storgi.ormlearningplatform.service;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.api.TagResponse;
import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.Tag;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.TagRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CourseTagServiceIntegrationTest {

    @Autowired
    private CourseTagService courseTagService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void addsTagToCourseAndReturnsIt() {
        Course course = createCourse();
        Tag tag = createTag();

        TagResponse added = courseTagService.addTag(course.getId(), tag.getId());

        assertEquals(tag.getId(), added.id());
        assertEquals(tag.getName(), added.name());

        List<TagResponse> tags = courseTagService.getCourseTags(course.getId());

        assertEquals(1, tags.size());
        assertEquals(tag.getId(), tags.getFirst().id());
    }

    @Test
    void doesNotCreateDuplicateAssociationWhenTagIsAddedTwice() {
        Course course = createCourse();
        Tag tag = createTag();

        courseTagService.addTag(course.getId(), tag.getId());
        courseTagService.addTag(course.getId(), tag.getId());

        List<TagResponse> tags = courseTagService.getCourseTags(course.getId());

        assertEquals(1, tags.size());
        assertEquals(tag.getId(), tags.getFirst().id());
    }

    @Test
    void removesTagFromCourseWithoutDeletingTag() {
        Course course = createCourse();
        Tag tag = createTag();

        courseTagService.addTag(course.getId(), tag.getId());
        courseTagService.removeTag(course.getId(), tag.getId());

        entityManager.flush();
        entityManager.clear();

        assertTrue(courseTagService.getCourseTags(course.getId()).isEmpty());
        assertTrue(tagRepository.existsById(tag.getId()));
    }

    @Test
    void returnsAllTagsAssignedToCourse() {
        Course course = createCourse();
        Tag javaTag = createTag();
        Tag ormTag = createTag();

        courseTagService.addTag(course.getId(), javaTag.getId());
        courseTagService.addTag(course.getId(), ormTag.getId());

        List<TagResponse> tags = courseTagService.getCourseTags(course.getId());

        assertEquals(2, tags.size());
        assertTrue(tags.stream().anyMatch(tag -> tag.id().equals(javaTag.getId())));
        assertTrue(tags.stream().anyMatch(tag -> tag.id().equals(ormTag.getId())));
    }

    @Test
    void rejectsMissingCourseOrTag() {
        Tag tag = createTag();

        assertThrows(ResourceNotFoundException.class,
                () -> courseTagService.addTag(-999L, tag.getId()));

        Course course = createCourse();

        assertThrows(ResourceNotFoundException.class,
                () -> courseTagService.addTag(course.getId(), -999L));
    }

    private Course createCourse() {
        String suffix = UUID.randomUUID().toString();

        User teacher = userRepository.save(new User(
                "Course Tag Teacher " + suffix,
                "course-tag-teacher-" + suffix + "@example.test",
                UserRole.TEACHER
        ));

        Category category = categoryRepository.save(new Category(
                "Course Tag Category " + suffix,
                "Category for course-tag integration test"
        ));

        return courseRepository.save(new Course(
                "Course Tag Test " + suffix,
                "Course for testing ManyToMany",
                5,
                category,
                teacher
        ));
    }

    private Tag createTag() {
        String suffix = UUID.randomUUID().toString();
        return tagRepository.save(new Tag("tag-" + suffix));
    }
}
