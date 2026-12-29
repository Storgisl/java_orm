package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.EnrollmentResponse;
import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.EnrollmentRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class EnrollmentServiceIntegrationTest {
    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Test
    void enrollsStudentAndReturnsEnrollmentInBothViews() {
        Fixture fixture = createFixture();

        Long enrollmentId = enrollmentService.enrollStudent(
                fixture.student().getId(), fixture.course().getId());

        assertNotNull(enrollmentId);
        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId(
                fixture.student().getId(), fixture.course().getId()));

        var studentEnrollments =
                enrollmentService.getStudentEnrollments(fixture.student().getId());
        var courseEnrollments =
                enrollmentService.getCourseEnrollments(fixture.course().getId());

        assertEquals(1, studentEnrollments.size());
        assertEquals(1, courseEnrollments.size());

        EnrollmentResponse response = studentEnrollments.getFirst();
        assertEquals(enrollmentId, response.id());
        assertEquals(fixture.course().getId(), response.courseId());
        assertEquals(fixture.student().getId(), response.studentId());
        assertEquals("ACTIVE", response.status().name());
    }

    @Test
    void rejectsDuplicateEnrollment() {
        Fixture fixture = createFixture();

        enrollmentService.enrollStudent(fixture.student().getId(), fixture.course().getId());

        assertThrows(IllegalStateException.class, () ->
                enrollmentService.enrollStudent(
                        fixture.student().getId(), fixture.course().getId()));

        assertEquals(1, enrollmentRepository.findByStudentId(fixture.student().getId()).size());
    }

    @Test
    void rejectsTeacherEnrollment() {
        Fixture fixture = createFixture();

        assertThrows(IllegalArgumentException.class, () ->
                enrollmentService.enrollStudent(
                        fixture.teacher().getId(), fixture.course().getId()));

        assertFalse(enrollmentRepository.existsByStudentIdAndCourseId(
                fixture.teacher().getId(), fixture.course().getId()));
    }

    @Test
    void unenrollsStudentWithoutDeletingCourseOrUser() {
        Fixture fixture = createFixture();
        enrollmentService.enrollStudent(fixture.student().getId(), fixture.course().getId());

        enrollmentService.unenrollStudent(fixture.student().getId(), fixture.course().getId());

        assertFalse(enrollmentRepository.existsByStudentIdAndCourseId(
                fixture.student().getId(), fixture.course().getId()));
        assertTrue(userRepository.existsById(fixture.student().getId()));
        assertTrue(courseRepository.existsById(fixture.course().getId()));
    }

    @Test
    void reportsMissingEnrollmentWhenUnenrolling() {
        Fixture fixture = createFixture();

        assertThrows(ResourceNotFoundException.class, () ->
                enrollmentService.unenrollStudent(
                        fixture.student().getId(), fixture.course().getId()));
    }

    private Fixture createFixture() {
        String suffix = UUID.randomUUID().toString();

        User student = userRepository.save(
                new User("Student " + suffix, "student-" + suffix + "@example.test", UserRole.STUDENT));
        User teacher = userRepository.save(
                new User("Teacher " + suffix, "teacher-" + suffix + "@example.test", UserRole.TEACHER));
        Category category = categoryRepository.save(
                new Category("Category " + suffix, "Enrollment integration test category"));
        Course course = courseRepository.save(
                new Course("Course " + suffix, "Enrollment integration test course",
                        10, category, teacher));

        return new Fixture(student, teacher, course);
    }

    private record Fixture(User student, User teacher, Course course) {
    }
}
