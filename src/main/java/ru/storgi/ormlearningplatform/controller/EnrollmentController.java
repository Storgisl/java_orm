package ru.storgi.ormlearningplatform.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.storgi.ormlearningplatform.dto.EnrollmentResponse;
import ru.storgi.ormlearningplatform.dto.api.EnrollmentCreateRequest;
import ru.storgi.ormlearningplatform.service.EnrollmentService;

@RestController
@RequestMapping("/api")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/courses/{courseId}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public void enroll(@PathVariable Long courseId,
                       @Valid @RequestBody EnrollmentCreateRequest request) {
        enrollmentService.enrollStudent(request.studentId(), courseId);
    }

    @DeleteMapping("/courses/{courseId}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long courseId, @PathVariable Long studentId) {
        enrollmentService.unenrollStudent(studentId, courseId);
    }

    @GetMapping("/users/{studentId}/enrollments")
    public List<EnrollmentResponse> getStudentEnrollments(@PathVariable Long studentId) {
        return enrollmentService.getStudentEnrollments(studentId);
    }

    @GetMapping("/courses/{courseId}/enrollments")
    public List<EnrollmentResponse> getCourseEnrollments(@PathVariable Long courseId) {
        return enrollmentService.getCourseEnrollments(courseId);
    }
}
