package ru.storgi.ormlearningplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.AnswerOptionInput;
import ru.storgi.ormlearningplatform.dto.QuizQuestionResponse;
import ru.storgi.ormlearningplatform.dto.QuizResultResponse;
import ru.storgi.ormlearningplatform.entity.AnswerOption;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.CourseModule;
import ru.storgi.ormlearningplatform.entity.Question;
import ru.storgi.ormlearningplatform.entity.Quiz;
import ru.storgi.ormlearningplatform.entity.QuizSubmission;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.QuestionType;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CourseModuleRepository;
import ru.storgi.ormlearningplatform.repository.EnrollmentRepository;
import ru.storgi.ormlearningplatform.repository.QuestionRepository;
import ru.storgi.ormlearningplatform.repository.QuizRepository;
import ru.storgi.ormlearningplatform.repository.QuizSubmissionRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class QuizService {
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final CourseModuleRepository courseModuleRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public QuizService(
            QuizRepository quizRepository,
            QuestionRepository questionRepository,
            QuizSubmissionRepository quizSubmissionRepository,
            CourseModuleRepository courseModuleRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.quizSubmissionRepository = quizSubmissionRepository;
        this.courseModuleRepository = courseModuleRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public Long createQuiz(
            Long teacherId,
            Long moduleId,
            String title,
            String description,
            Integer timeLimitSeconds
    ) {
        requireText(title, "Название теста");
        if (timeLimitSeconds != null && timeLimitSeconds <= 0) {
            throw new IllegalArgumentException("Ограничение времени должно быть больше нуля");
        }

        User teacher = findUser(teacherId);
        requireRole(teacher, UserRole.TEACHER, "Создавать тесты может только преподаватель");

        CourseModule module = courseModuleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Модуль с ID " + moduleId + " не найден"));

        Course course = module.getCourse();
        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new IllegalArgumentException(
                    "Преподаватель может создавать тесты только в собственных курсах");
        }

        if (quizRepository.findByCourseModuleId(moduleId).isPresent()) {
            throw new IllegalStateException("В этом модуле уже существует тест");
        }

        Quiz quiz = new Quiz(title, description, timeLimitSeconds);
        module.setQuiz(quiz);
        return quizRepository.save(quiz).getId();
    }

    @Transactional
    public Long addQuestion(
            Long teacherId,
            Long quizId,
            String questionText,
            QuestionType type,
            Integer orderIndex,
            List<AnswerOptionInput> options
    ) {
        requireText(questionText, "Текст вопроса");
        if (type == null) {
            throw new IllegalArgumentException("Тип вопроса обязателен");
        }
        if (orderIndex == null || orderIndex <= 0) {
            throw new IllegalArgumentException("Порядковый номер вопроса должен быть больше нуля");
        }
        validateOptions(type, options);

        User teacher = findUser(teacherId);
        requireRole(teacher, UserRole.TEACHER, "Добавлять вопросы может только преподаватель");

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Тест с ID " + quizId + " не найден"));

        Long ownerId = quiz.getCourseModule().getCourse().getTeacher().getId();
        if (!ownerId.equals(teacherId)) {
            throw new IllegalArgumentException(
                    "Преподаватель может редактировать только собственные тесты");
        }

        boolean orderAlreadyUsed = questionRepository
                .findByQuizIdOrderByOrderIndexAsc(quizId).stream()
                .anyMatch(question -> question.getOrderIndex().equals(orderIndex));
        if (orderAlreadyUsed) {
            throw new IllegalStateException("В тесте уже есть вопрос с таким порядковым номером");
        }

        Question question = new Question(questionText, type, orderIndex);
        for (int i = 0; i < options.size(); i++) {
            AnswerOptionInput input = options.get(i);
            question.addAnswerOption(new AnswerOption(input.text(), input.correct(), i + 1));
        }

        quiz.addQuestion(question);

        // Quiz already exists. Persist the new owning-side Question explicitly
        // and flush so IDENTITY-generated question/option IDs are available
        // before this service method returns.
        Question savedQuestion = questionRepository.saveAndFlush(question);
        return savedQuestion.getId();
    }

    /**
     * Returns only question and option text/IDs. The correct-answer flag
     * is intentionally not exposed to students.
     */
    @Transactional(readOnly = true)
    public List<QuizQuestionResponse> getQuestionsForStudent(Long studentId, Long quizId) {
        User student = findUser(studentId);
        requireRole(student, UserRole.STUDENT, "Проходить тесты может только студент");

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Тест с ID " + quizId + " не найден"));

        Long courseId = quiz.getCourseModule().getCourse().getId();
        requireEnrollment(studentId, courseId);

        return quiz.getQuestions().stream()
                .map(question -> new QuizQuestionResponse(
                        question.getId(),
                        question.getQuestionText(),
                        question.getType(),
                        question.getOrderIndex(),
                        question.getAnswerOptions().stream()
                                .map(option -> new QuizQuestionResponse.AnswerOptionResponse(
                                        option.getId(),
                                        option.getOptionText(),
                                        option.getOrderIndex()
                                ))
                                .toList()
                ))
                .toList();
    }

    /**
     * answers maps question ID to the set of selected answer-option IDs.
     * A question omitted from the map is treated as unanswered.
     */
    @Transactional
    public QuizResultResponse takeQuiz(
            Long studentId,
            Long quizId,
            Map<Long, Set<Long>> answers
    ) {
        User student = findUser(studentId);
        requireRole(student, UserRole.STUDENT, "Проходить тесты может только студент");

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Тест с ID " + quizId + " не найден"));

        Long courseId = quiz.getCourseModule().getCourse().getId();
        requireEnrollment(studentId, courseId);

        List<Question> questions = quiz.getQuestions();
        if (questions.isEmpty()) {
            throw new IllegalStateException("Нельзя пройти тест без вопросов");
        }

        Map<Long, Question> questionsById = questions.stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));

        Map<Long, Set<Long>> submittedAnswers = answers == null ? Map.of() : answers;
        for (Map.Entry<Long, Set<Long>> entry : submittedAnswers.entrySet()) {
            Question question = questionsById.get(entry.getKey());
            if (question == null) {
                throw new IllegalArgumentException(
                        "Вопрос " + entry.getKey() + " не относится к этому тесту");
            }
            Set<Long> selected = entry.getValue() == null ? Set.of() : entry.getValue();
            Set<Long> availableOptionIds = question.getAnswerOptions().stream()
                    .map(AnswerOption::getId)
                    .collect(Collectors.toSet());
            if (!availableOptionIds.containsAll(selected)) {
                throw new IllegalArgumentException(
                        "Один или несколько вариантов не относятся к вопросу " + question.getId());
            }
            if (question.getType() == QuestionType.SINGLE_CHOICE && selected.size() > 1) {
                throw new IllegalArgumentException(
                        "Для вопроса с одиночным выбором можно отметить только один вариант");
            }
        }

        int correctCount = 0;
        for (Question question : questions) {
            Set<Long> expected = question.getAnswerOptions().stream()
                    .filter(AnswerOption::getCorrect)
                    .map(AnswerOption::getId)
                    .collect(Collectors.toSet());
            Set<Long> selected = submittedAnswers.getOrDefault(question.getId(), Set.of());
            if (selected == null) {
                selected = Set.of();
            } else {
                selected = new HashSet<>(selected);
            }
            if (selected.equals(expected)) {
                correctCount++;
            }
        }

        int total = questions.size();
        BigDecimal score = BigDecimal.valueOf(correctCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        QuizSubmission result = new QuizSubmission(
                quiz, student, score, correctCount, total);
        QuizSubmission saved = quizSubmissionRepository.save(result);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<QuizResultResponse> getStudentResults(Long studentId) {
        User student = findUser(studentId);
        requireRole(student, UserRole.STUDENT, "Результаты доступны студенту");

        return quizSubmissionRepository.findByStudentIdOrderByTakenAtDesc(studentId)
                .stream()
                .map(QuizService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuizResultResponse> getQuizResults(Long teacherId, Long quizId) {
        User teacher = findUser(teacherId);
        requireRole(teacher, UserRole.TEACHER, "Просматривать результаты теста может преподаватель");

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Тест с ID " + quizId + " не найден"));

        Long ownerId = quiz.getCourseModule().getCourse().getTeacher().getId();
        if (!ownerId.equals(teacherId)) {
            throw new IllegalArgumentException(
                    "Преподаватель может просматривать результаты только собственных тестов");
        }

        return quizSubmissionRepository.findByQuizIdOrderByTakenAtDesc(quizId)
                .stream()
                .map(QuizService::toResponse)
                .toList();
    }

    private void requireEnrollment(Long studentId, Long courseId) {
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalStateException("Для работы с тестом необходимо записаться на курс");
        }
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Пользователь с ID " + userId + " не найден"));
    }

    private static void requireRole(User user, UserRole expected, String message) {
        if (user.getRole() != expected) {
            throw new IllegalArgumentException(message);
        }
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не должно быть пустым");
        }
    }

    private static void validateOptions(QuestionType type, List<AnswerOptionInput> options) {
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("У вопроса должно быть не менее двух вариантов ответа");
        }
        if (options.stream().anyMatch(option -> option == null
                || option.text() == null || option.text().isBlank())) {
            throw new IllegalArgumentException("Текст каждого варианта ответа обязателен");
        }

        long correctCount = options.stream().filter(AnswerOptionInput::correct).count();
        if (correctCount == 0) {
            throw new IllegalArgumentException("У вопроса должен быть хотя бы один правильный ответ");
        }
        if (type == QuestionType.SINGLE_CHOICE && correctCount != 1) {
            throw new IllegalArgumentException(
                    "Для SINGLE_CHOICE должен быть ровно один правильный вариант");
        }
    }

    private static QuizResultResponse toResponse(QuizSubmission submission) {
        Quiz quiz = submission.getQuiz();
        User student = submission.getStudent();

        return new QuizResultResponse(
                submission.getId(),
                quiz.getId(),
                quiz.getTitle(),
                student.getId(),
                student.getName(),
                submission.getScore(),
                submission.getCorrectAnswers(),
                submission.getTotalQuestions(),
                submission.getTakenAt()
        );
    }
}
