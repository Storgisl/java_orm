package ru.storgi.ormlearningplatform.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.AnswerOptionInput;
import ru.storgi.ormlearningplatform.dto.QuizQuestionResponse;
import ru.storgi.ormlearningplatform.dto.QuizResultResponse;
import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.QuestionType;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.QuizSubmissionRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class QuizServiceIntegrationTest {
    @Autowired
    private QuizService quizService;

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

    @Autowired
    private QuizSubmissionRepository quizSubmissionRepository;

    @Test
    void createsQuizAndStudentQuestionViewDoesNotExposeCorrectness() {
        Fixture fixture = createFixture();
        Long quizId = createQuiz(fixture);

        Long questionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "What is JPA?",
                QuestionType.SINGLE_CHOICE, 1, singleChoiceOptions());

        List<QuizQuestionResponse> questions =
                quizService.getQuestionsForStudent(fixture.student().getId(), quizId);

        assertNotNull(questionId);
        assertEquals(1, questions.size());
        assertEquals(questionId, questions.getFirst().id());
        assertEquals(2, questions.getFirst().options().size());
        assertEquals("What is JPA?", questions.getFirst().text());
    }

    @Test
    void rejectsAnotherTeachersQuizCreation() {
        Fixture fixture = createFixture();

        assertThrows(IllegalArgumentException.class, () ->
                quizService.createQuiz(
                        fixture.otherTeacher().getId(), fixture.moduleId(),
                        "Foreign quiz", "Should not be allowed", 600));
    }

    @Test
    void recordsPerfectQuizResultAndExposesItToStudentAndTeacher() {
        Fixture fixture = createFixture();
        Long quizId = createQuiz(fixture);
        Long singleQuestionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "Choose JPA definition",
                QuestionType.SINGLE_CHOICE, 1, singleChoiceOptions());
        Long multiQuestionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "Choose ORM features",
                QuestionType.MULTIPLE_CHOICE, 2, multipleChoiceOptions());

        List<QuizQuestionResponse> questionView =
                quizService.getQuestionsForStudent(fixture.student().getId(), quizId);
        Set<Long> singleCorrect = optionIds(questionView, singleQuestionId,
                option -> option.text().equals("Persistence specification"));
        Set<Long> multiCorrect = optionIds(questionView, multiQuestionId,
                option -> option.text().startsWith("Correct"));

        QuizResultResponse result = quizService.takeQuiz(
                fixture.student().getId(), quizId,
                Map.of(singleQuestionId, singleCorrect, multiQuestionId, multiCorrect));

        assertEquals(0, new BigDecimal("100.00").compareTo(result.score()));
        assertEquals(2, result.correctAnswers());
        assertEquals(2, result.totalQuestions());
        assertEquals(1, quizService.getStudentResults(fixture.student().getId()).size());
        assertEquals(1, quizService.getQuizResults(fixture.teacher().getId(), quizId).size());
        assertEquals(1, quizSubmissionRepository.findByQuizIdOrderByTakenAtDesc(quizId).size());
    }

    @Test
    void calculatesPartialScoreForIncorrectAnswer() {
        Fixture fixture = createFixture();
        Long quizId = createQuiz(fixture);
        Long singleQuestionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "Choose JPA definition",
                QuestionType.SINGLE_CHOICE, 1, singleChoiceOptions());
        Long multiQuestionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "Choose ORM features",
                QuestionType.MULTIPLE_CHOICE, 2, multipleChoiceOptions());

        List<QuizQuestionResponse> questionView =
                quizService.getQuestionsForStudent(fixture.student().getId(), quizId);
        Set<Long> wrongSingle = optionIds(questionView, singleQuestionId,
                option -> option.text().equals("A database server"));
        Set<Long> multiCorrect = optionIds(questionView, multiQuestionId,
                option -> option.text().startsWith("Correct"));

        QuizResultResponse result = quizService.takeQuiz(
                fixture.student().getId(), quizId,
                Map.of(singleQuestionId, wrongSingle, multiQuestionId, multiCorrect));

        assertEquals(0, new BigDecimal("50.00").compareTo(result.score()));
        assertEquals(1, result.correctAnswers());
        assertEquals(2, result.totalQuestions());
    }

    @Test
    void rejectsStudentWhoIsNotEnrolled() {
        Fixture fixture = createFixture();
        User anotherStudent = userRepository.save(new User(
                "Unenrolled " + UUID.randomUUID(),
                "unenrolled-" + UUID.randomUUID() + "@example.test",
                UserRole.STUDENT));
        Long quizId = createQuiz(fixture);
        Long questionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "Question",
                QuestionType.SINGLE_CHOICE, 1, singleChoiceOptions());

        assertThrows(IllegalStateException.class, () ->
                quizService.takeQuiz(anotherStudent.getId(), quizId, Map.of(questionId, Set.of())));
    }

    @Test
    void rejectsOptionThatDoesNotBelongToQuestion() {
        Fixture fixture = createFixture();
        Long quizId = createQuiz(fixture);
        Long firstQuestionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "Question one",
                QuestionType.SINGLE_CHOICE, 1, singleChoiceOptions());
        Long secondQuestionId = quizService.addQuestion(
                fixture.teacher().getId(), quizId, "Question two",
                QuestionType.SINGLE_CHOICE, 2, singleChoiceOptions());

        List<QuizQuestionResponse> view =
                quizService.getQuestionsForStudent(fixture.student().getId(), quizId);
        Long optionFromSecondQuestion = view.stream()
                .filter(question -> question.id().equals(secondQuestionId))
                .findFirst().orElseThrow().options().getFirst().id();

        assertThrows(IllegalArgumentException.class, () ->
                quizService.takeQuiz(
                        fixture.student().getId(), quizId,
                        Map.of(firstQuestionId, Set.of(optionFromSecondQuestion))));
    }

    @Test
    void rejectsMultipleCorrectOptionsForSingleChoiceQuestion() {
        Fixture fixture = createFixture();
        Long quizId = createQuiz(fixture);

        List<AnswerOptionInput> invalid = List.of(
                new AnswerOptionInput("Correct A", true),
                new AnswerOptionInput("Correct B", true)
        );

        assertThrows(IllegalArgumentException.class, () ->
                quizService.addQuestion(
                        fixture.teacher().getId(), quizId, "Invalid single choice",
                        QuestionType.SINGLE_CHOICE, 1, invalid));
    }

    @Test
    void rejectsSecondQuizInSameModule() {
        Fixture fixture = createFixture();
        createQuiz(fixture);

        assertThrows(IllegalStateException.class, () ->
                quizService.createQuiz(
                        fixture.teacher().getId(), fixture.moduleId(),
                        "Second quiz", "Duplicate module quiz", 300));
    }

    @Test
    void rejectsDuplicateQuestionOrderIndex() {
        Fixture fixture = createFixture();
        Long quizId = createQuiz(fixture);
        quizService.addQuestion(
                fixture.teacher().getId(), quizId, "First",
                QuestionType.SINGLE_CHOICE, 1, singleChoiceOptions());

        assertThrows(IllegalStateException.class, () ->
                quizService.addQuestion(
                        fixture.teacher().getId(), quizId, "Duplicate order",
                        QuestionType.SINGLE_CHOICE, 1, singleChoiceOptions()));
    }

    private Long createQuiz(Fixture fixture) {
        return quizService.createQuiz(
                fixture.teacher().getId(), fixture.moduleId(),
                "Quiz " + UUID.randomUUID(), "Quiz integration test", 600);
    }

    private Fixture createFixture() {
        String suffix = UUID.randomUUID().toString();
        User student = userRepository.save(new User(
                "Student " + suffix, "student-" + suffix + "@example.test", UserRole.STUDENT));
        User teacher = userRepository.save(new User(
                "Teacher " + suffix, "teacher-" + suffix + "@example.test", UserRole.TEACHER));
        User otherTeacher = userRepository.save(new User(
                "Other teacher " + suffix, "other-teacher-" + suffix + "@example.test", UserRole.TEACHER));

        Category category = categoryRepository.save(
                new Category("Category " + suffix, "Quiz integration test category"));
        Course course = courseRepository.save(
                new Course("Course " + suffix, "Quiz integration test course",
                        10, category, teacher));
        Long moduleId = courseService.addModule(
                course.getId(), "Module " + suffix, "Quiz test module", 1);

        enrollmentService.enrollStudent(student.getId(), course.getId());
        return new Fixture(student, teacher, otherTeacher, moduleId);
    }

    private static List<AnswerOptionInput> singleChoiceOptions() {
        return List.of(
                new AnswerOptionInput("Persistence specification", true),
                new AnswerOptionInput("A database server", false)
        );
    }

    private static List<AnswerOptionInput> multipleChoiceOptions() {
        return List.of(
                new AnswerOptionInput("Correct: lazy loading", true),
                new AnswerOptionInput("Correct: entity mapping", true),
                new AnswerOptionInput("Incorrect: HTML styling", false)
        );
    }

    private static Set<Long> optionIds(
            List<QuizQuestionResponse> questions,
            Long questionId,
            Predicate<QuizQuestionResponse.AnswerOptionResponse> predicate
    ) {
        return questions.stream()
                .filter(question -> question.id().equals(questionId))
                .findFirst().orElseThrow()
                .options().stream()
                .filter(predicate)
                .map(QuizQuestionResponse.AnswerOptionResponse::id)
                .collect(java.util.stream.Collectors.toSet());
    }

    private record Fixture(
            User student,
            User teacher,
            User otherTeacher,
            Long moduleId
    ) {
    }
}
