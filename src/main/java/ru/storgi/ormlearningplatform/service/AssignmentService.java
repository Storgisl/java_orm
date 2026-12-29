package ru.storgi.ormlearningplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.SubmissionResponse;
import ru.storgi.ormlearningplatform.entity.Assignment;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.Lesson;
import ru.storgi.ormlearningplatform.entity.Submission;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.SubmissionStatus;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.AssignmentRepository;
import ru.storgi.ormlearningplatform.repository.EnrollmentRepository;
import ru.storgi.ormlearningplatform.repository.LessonRepository;
import ru.storgi.ormlearningplatform.repository.SubmissionRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            SubmissionRepository submissionRepository,
            LessonRepository lessonRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public Long createAssignment(
            Long teacherId,
            Long lessonId,
            String title,
            String description,
            Instant dueAt,
            BigDecimal maxScore
    ) {
        requireText(title, "Название задания");
        requireText(description, "Описание задания");
        requirePositive(maxScore, "Максимальный балл");

        User teacher = findUser(teacherId);
        requireRole(teacher, UserRole.TEACHER, "Создавать задания может только преподаватель");

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Урок с ID " + lessonId + " не найден"));

        Course course = lesson.getCourseModule().getCourse();
        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new IllegalArgumentException(
                    "Преподаватель может создавать задания только в собственных курсах");
        }

        Assignment assignment = new Assignment(title, description, dueAt, maxScore);
        lesson.addAssignment(assignment);

        return assignmentRepository.save(assignment).getId();
    }

    @Transactional
    public Long submitAssignment(Long studentId, Long assignmentId, String content) {
        requireText(content, "Содержимое решения");

        User student = findUser(studentId);
        requireRole(student, UserRole.STUDENT, "Отправлять решения может только студент");

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Задание с ID " + assignmentId + " не найдено"));

        Long courseId = assignment.getLesson().getCourseModule().getCourse().getId();
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalStateException("Для отправки решения необходимо записаться на курс");
        }

        if (submissionRepository.existsByStudentIdAndAssignmentId(studentId, assignmentId)) {
            throw new IllegalStateException("Студент уже отправил решение этого задания");
        }

        Submission submission = new Submission(assignment, student, content);
        return submissionRepository.save(submission).getId();
    }

    @Transactional
    public void gradeSubmission(
            Long teacherId,
            Long submissionId,
            BigDecimal score,
            String feedback
    ) {
        requireNonNegative(score, "Оценка");

        User teacher = findUser(teacherId);
        requireRole(teacher, UserRole.TEACHER, "Проверять решения может только преподаватель");

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Решение с ID " + submissionId + " не найдено"));

        Course course = submission.getAssignment().getLesson()
                .getCourseModule().getCourse();

        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new IllegalArgumentException(
                    "Преподаватель может проверять решения только по собственным курсам");
        }

        if (score.compareTo(submission.getAssignment().getMaxScore()) > 0) {
            throw new IllegalArgumentException(
                    "Оценка не может превышать максимальный балл задания: "
                            + submission.getAssignment().getMaxScore());
        }

        submission.setScore(score);
        submission.setFeedback(feedback);
        submission.setStatus(SubmissionStatus.REVIEWED);
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getAssignmentSubmissions(Long teacherId, Long assignmentId) {
        User teacher = findUser(teacherId);
        requireRole(teacher, UserRole.TEACHER, "Просматривать все решения может только преподаватель");

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Задание с ID " + assignmentId + " не найдено"));

        Long ownerId = assignment.getLesson().getCourseModule().getCourse().getTeacher().getId();
        if (!ownerId.equals(teacherId)) {
            throw new IllegalArgumentException(
                    "Преподаватель может просматривать решения только по собственным курсам");
        }

        return submissionRepository.findByAssignmentIdOrderBySubmittedAtDesc(assignmentId)
                .stream()
                .map(AssignmentService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getStudentSubmissions(Long studentId) {
        User student = findUser(studentId);
        requireRole(student, UserRole.STUDENT, "Список собственных решений доступен студенту");

        return submissionRepository.findByStudentIdOrderBySubmittedAtDesc(studentId)
                .stream()
                .map(AssignmentService::toResponse)
                .toList();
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

    private static void requirePositive(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " должен быть больше нуля");
        }
    }

    private static void requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " не может быть отрицательным");
        }
    }

    private static SubmissionResponse toResponse(Submission submission) {
        Assignment assignment = submission.getAssignment();
        User student = submission.getStudent();

        return new SubmissionResponse(
                submission.getId(),
                assignment.getId(),
                assignment.getTitle(),
                student.getId(),
                student.getName(),
                submission.getContent(),
                submission.getSubmittedAt(),
                submission.getScore(),
                assignment.getMaxScore(),
                submission.getFeedback(),
                submission.getStatus()
        );
    }
}
