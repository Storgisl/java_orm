package ru.storgi.ormlearningplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.storgi.ormlearningplatform.dto.EnrollmentResponse;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.Enrollment;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.EnrollmentRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;

import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            CourseRepository courseRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    /**
     * Enrolls a student in a course. The database unique constraint remains
     * the final protection against concurrent duplicate requests.
     */
    @Transactional
    public Long enrollStudent(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Пользователь с ID " + studentId + " не найден"));

        if (student.getRole() != UserRole.STUDENT) {
            throw new IllegalArgumentException("На курс может записаться только пользователь с ролью STUDENT");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Курс с ID " + courseId + " не найден"));

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalStateException("Студент уже записан на этот курс");
        }

        Enrollment enrollment = new Enrollment(student, course);
        return enrollmentRepository.save(enrollment).getId();
    }

    /**
     * Removes the enrollment record. Course and student entities are not
     * deleted because Enrollment is an independent association entity.
     */
    @Transactional
    public void unenrollStudent(Long studentId, Long courseId) {
        long deleted = enrollmentRepository.deleteByStudentIdAndCourseId(studentId, courseId);
        if (deleted == 0) {
            throw new ResourceNotFoundException(
                    "Запись студента " + studentId + " на курс " + courseId + " не найдена");
        }
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getStudentEnrollments(Long studentId) {
        if (!userRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Пользователь с ID " + studentId + " не найден");
        }

        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(EnrollmentService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getCourseEnrollments(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Курс с ID " + courseId + " не найден");
        }

        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(EnrollmentService::toResponse)
                .toList();
    }

    private static EnrollmentResponse toResponse(Enrollment enrollment) {
        // Map LAZY references while the read-only transaction is active.
        User student = enrollment.getStudent();
        Course course = enrollment.getCourse();

        return new EnrollmentResponse(
                enrollment.getId(),
                student.getId(),
                student.getName(),
                course.getId(),
                course.getTitle(),
                enrollment.getStatus(),
                enrollment.getEnrolledAt()
        );
    }
}
