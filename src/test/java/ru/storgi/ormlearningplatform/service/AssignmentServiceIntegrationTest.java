package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.SubmissionResponse;
import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.SubmissionStatus;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AssignmentServiceIntegrationTest {
    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Test
    void createsAssignmentForCourseTeacherAndRejectsStudentCreator() {
        Fixture fixture = createFixture();

        Long assignmentId = assignmentService.createAssignment(
                fixture.teacher().getId(), fixture.lessonId(),
                "ORM homework", "Describe entity relationships",
                Instant.now().plusSeconds(86_400), BigDecimal.valueOf(100));

        assertNotNull(assignmentId);

        assertThrows(IllegalArgumentException.class, () ->
                assignmentService.createAssignment(
                        fixture.student().getId(), fixture.lessonId(),
                        "Invalid homework", "Student must not create it",
                        null, BigDecimal.valueOf(100)));
    }

    @Test
    void enrolledStudentCanSubmitAndBothSidesCanReadSubmission() {
        Fixture fixture = createFixture();
        enrollmentService.enrollStudent(fixture.student().getId(), fixture.courseId());

        Long assignmentId = createAssignment(fixture);
        Long submissionId = assignmentService.submitAssignment(
                fixture.student().getId(), assignmentId, "My solution");

        assertNotNull(submissionId);

        var studentView = assignmentService.getStudentSubmissions(fixture.student().getId());
        var teacherView = assignmentService.getAssignmentSubmissions(
                fixture.teacher().getId(), assignmentId);

        assertEquals(1, studentView.size());
        assertEquals(1, teacherView.size());
        assertEquals(submissionId, studentView.getFirst().id());
        assertEquals("My solution", teacherView.getFirst().content());
        assertNull(studentView.getFirst().score());
        assertEquals(SubmissionStatus.SUBMITTED, studentView.getFirst().status());
    }

    @Test
    void rejectsSecondSubmissionForSameAssignment() {
        Fixture fixture = createFixture();
        enrollmentService.enrollStudent(fixture.student().getId(), fixture.courseId());
        Long assignmentId = createAssignment(fixture);

        assignmentService.submitAssignment(fixture.student().getId(), assignmentId, "First solution");

        assertThrows(IllegalStateException.class, () ->
                assignmentService.submitAssignment(
                        fixture.student().getId(), assignmentId, "Second solution"));
    }

    @Test
    void rejectsSubmissionWhenStudentIsNotEnrolled() {
        Fixture fixture = createFixture();
        Long assignmentId = createAssignment(fixture);

        assertThrows(IllegalStateException.class, () ->
                assignmentService.submitAssignment(
                        fixture.student().getId(), assignmentId, "Not enrolled"));
    }

    @Test
    void owningTeacherCanGradeSubmissionAndStudentCanSeeResult() {
        Fixture fixture = createFixture();
        enrollmentService.enrollStudent(fixture.student().getId(), fixture.courseId());
        Long assignmentId = createAssignment(fixture);
        Long submissionId = assignmentService.submitAssignment(
                fixture.student().getId(), assignmentId, "Completed solution");

        assignmentService.gradeSubmission(
                fixture.teacher().getId(), submissionId,
                BigDecimal.valueOf(87), "Good work");

        SubmissionResponse result =
                assignmentService.getStudentSubmissions(fixture.student().getId()).getFirst();

        assertEquals(BigDecimal.valueOf(87), result.score());
        assertEquals(BigDecimal.valueOf(100), result.maxScore());
        assertEquals("Good work", result.feedback());
        assertEquals(SubmissionStatus.REVIEWED, result.status());
    }

    @Test
    void anotherTeacherCannotGradeSubmission() {
        Fixture fixture = createFixture();
        enrollmentService.enrollStudent(fixture.student().getId(), fixture.courseId());
        Long assignmentId = createAssignment(fixture);
        Long submissionId = assignmentService.submitAssignment(
                fixture.student().getId(), assignmentId, "Completed solution");

        assertThrows(IllegalArgumentException.class, () ->
                assignmentService.gradeSubmission(
                        fixture.otherTeacher().getId(), submissionId,
                        BigDecimal.valueOf(50), "Not your course"));
    }

    @Test
    void rejectsScoreAboveAssignmentMaximum() {
        Fixture fixture = createFixture();
        enrollmentService.enrollStudent(fixture.student().getId(), fixture.courseId());
        Long assignmentId = createAssignment(fixture);
        Long submissionId = assignmentService.submitAssignment(
                fixture.student().getId(), assignmentId, "Completed solution");

        assertThrows(IllegalArgumentException.class, () ->
                assignmentService.gradeSubmission(
                        fixture.teacher().getId(), submissionId,
                        BigDecimal.valueOf(101), "Impossible score"));
    }

    private Long createAssignment(Fixture fixture) {
        return assignmentService.createAssignment(
                fixture.teacher().getId(), fixture.lessonId(),
                "Assignment " + UUID.randomUUID(), "Integration test assignment",
                Instant.now().plusSeconds(86_400), BigDecimal.valueOf(100));
    }

    private Fixture createFixture() {
        String suffix = UUID.randomUUID().toString();

        User student = userRepository.save(
                new User("Student " + suffix, "student-" + suffix + "@example.test", UserRole.STUDENT));
        User teacher = userRepository.save(
                new User("Teacher " + suffix, "teacher-" + suffix + "@example.test", UserRole.TEACHER));
        User otherTeacher = userRepository.save(
                new User("Other teacher " + suffix, "other-teacher-" + suffix + "@example.test", UserRole.TEACHER));

        Category category = categoryRepository.save(
                new Category("Category " + suffix, "Assignment integration test category"));
        Course course = courseRepository.save(
                new Course("Course " + suffix, "Assignment integration test course",
                        10, category, teacher));

        Long moduleId = courseService.addModule(
                course.getId(), "Module " + suffix, "Test module", 1);
        Long lessonId = courseService.addLesson(
                moduleId, "Lesson " + suffix, "Test lesson content", null, 1);

        return new Fixture(student, teacher, otherTeacher, course.getId(), lessonId);
    }

    private record Fixture(
            User student,
            User teacher,
            User otherTeacher,
            Long courseId,
            Long lessonId
    ) {
    }
}
