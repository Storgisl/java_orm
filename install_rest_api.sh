#!/usr/bin/env bash
set -Eeuo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

BASE="src/main/java/ru/storgi/ormlearningplatform"
mkdir -p "$BASE"/{controller,dto/api,exception}

write_file() {
    local path="$1"
    mkdir -p "$(dirname "$path")"
    cat > "$path"
}

echo "Installing REST API..."

write_file "$BASE/dto/api/ApiIdResponse.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

public record ApiIdResponse(Long id) {
}
JAVA

write_file "$BASE/dto/api/CourseCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseCreateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String description,
        @NotNull @Positive Integer durationHours,
        @NotNull @Positive Long categoryId,
        @NotNull @Positive Long teacherId
) {
}
JAVA

write_file "$BASE/dto/api/CourseUpdateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseUpdateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String description,
        @Positive Integer durationHours
) {
}
JAVA

write_file "$BASE/dto/api/ModuleCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ModuleCreateRequest(
        @NotBlank String title,
        String description,
        @NotNull @PositiveOrZero Integer orderIndex
) {
}
JAVA

write_file "$BASE/dto/api/LessonCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record LessonCreateRequest(
        @NotBlank String title,
        String content,
        String videoUrl,
        @NotNull @PositiveOrZero Integer orderIndex
) {
}
JAVA

write_file "$BASE/dto/api/EnrollmentCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EnrollmentCreateRequest(
        @NotNull @Positive Long studentId
) {
}
JAVA

write_file "$BASE/dto/api/AssignmentCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

public record AssignmentCreateRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank String title,
        String description,
        Instant dueAt,
        @NotNull @DecimalMin("0.01") BigDecimal maxScore
) {
}
JAVA

write_file "$BASE/dto/api/SubmissionCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SubmissionCreateRequest(
        @NotNull @Positive Long studentId,
        @NotBlank String content
) {
}
JAVA

write_file "$BASE/dto/api/GradeSubmissionRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record GradeSubmissionRequest(
        @NotNull @Positive Long teacherId,
        @NotNull @DecimalMin("0.00") BigDecimal score,
        String feedback
) {
}
JAVA

write_file "$BASE/dto/api/QuizCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record QuizCreateRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank String title,
        String description,
        @NotNull @PositiveOrZero Integer timeLimitSeconds
) {
}
JAVA

write_file "$BASE/dto/api/QuestionCreateRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import ru.storgi.ormlearningplatform.model.QuestionType;
import ru.storgi.ormlearningplatform.dto.AnswerOptionInput;

public record QuestionCreateRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank String questionText,
        @NotNull QuestionType type,
        @NotNull @PositiveOrZero Integer orderIndex,
        @NotNull @Valid List<AnswerOptionInput> options
) {
}
JAVA

write_file "$BASE/dto/api/QuizAttemptRequest.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Map;
import java.util.Set;

public record QuizAttemptRequest(
        @NotNull @Positive Long studentId,
        @NotNull Map<@Positive Long, Set<@Positive Long>> answers
) {
}
JAVA

write_file "$BASE/dto/api/ApiErrorResponse.java" <<'JAVA'
package ru.storgi.ormlearningplatform.dto.api;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors
) {
}
JAVA

write_file "$BASE/controller/CourseController.java" <<'JAVA'
package ru.storgi.ormlearningplatform.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.storgi.ormlearningplatform.dto.CourseOutlineResponse;
import ru.storgi.ormlearningplatform.dto.api.*;
import ru.storgi.ormlearningplatform.service.CourseService;

@RestController
@RequestMapping("/api")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse createCourse(@Valid @RequestBody CourseCreateRequest request) {
        return new ApiIdResponse(courseService.createCourse(
                request.title(), request.description(), request.durationHours(),
                request.categoryId(), request.teacherId()));
    }

    @GetMapping("/courses/{courseId}")
    public CourseOutlineResponse getCourse(@PathVariable Long courseId) {
        return courseService.getCourseOutline(courseId);
    }

    @PutMapping("/courses/{courseId}")
    public CourseOutlineResponse updateCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseUpdateRequest request) {
        courseService.updateCourse(courseId, request.title(),
                request.description(), request.durationHours());
        return courseService.getCourseOutline(courseId);
    }

    @PostMapping("/courses/{courseId}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse addModule(
            @PathVariable Long courseId,
            @Valid @RequestBody ModuleCreateRequest request) {
        return new ApiIdResponse(courseService.addModule(courseId,
                request.title(), request.description(), request.orderIndex()));
    }

    @PostMapping("/modules/{moduleId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse addLesson(
            @PathVariable Long moduleId,
            @Valid @RequestBody LessonCreateRequest request) {
        return new ApiIdResponse(courseService.addLesson(moduleId,
                request.title(), request.content(), request.videoUrl(), request.orderIndex()));
    }
}
JAVA

write_file "$BASE/controller/EnrollmentController.java" <<'JAVA'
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
JAVA

write_file "$BASE/controller/AssignmentController.java" <<'JAVA'
package ru.storgi.ormlearningplatform.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.storgi.ormlearningplatform.dto.SubmissionResponse;
import ru.storgi.ormlearningplatform.dto.api.*;
import ru.storgi.ormlearningplatform.service.AssignmentService;

@RestController
@RequestMapping("/api")
public class AssignmentController {
    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping("/lessons/{lessonId}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse createAssignment(
            @PathVariable Long lessonId,
            @Valid @RequestBody AssignmentCreateRequest request) {
        return new ApiIdResponse(assignmentService.createAssignment(
                request.teacherId(), lessonId, request.title(), request.description(),
                request.dueAt(), request.maxScore()));
    }

    @PostMapping("/assignments/{assignmentId}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse submit(
            @PathVariable Long assignmentId,
            @Valid @RequestBody SubmissionCreateRequest request) {
        return new ApiIdResponse(assignmentService.submitAssignment(
                request.studentId(), assignmentId, request.content()));
    }

    @PatchMapping("/submissions/{submissionId}/grade")
    public void grade(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeSubmissionRequest request) {
        assignmentService.gradeSubmission(request.teacherId(), submissionId,
                request.score(), request.feedback());
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public List<SubmissionResponse> getAssignmentSubmissions(
            @PathVariable Long assignmentId, @RequestParam Long teacherId) {
        return assignmentService.getAssignmentSubmissions(teacherId, assignmentId);
    }

    @GetMapping("/users/{studentId}/submissions")
    public List<SubmissionResponse> getStudentSubmissions(@PathVariable Long studentId) {
        return assignmentService.getStudentSubmissions(studentId);
    }
}
JAVA

write_file "$BASE/controller/QuizController.java" <<'JAVA'
package ru.storgi.ormlearningplatform.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.storgi.ormlearningplatform.dto.QuizQuestionResponse;
import ru.storgi.ormlearningplatform.dto.QuizResultResponse;
import ru.storgi.ormlearningplatform.dto.api.*;
import ru.storgi.ormlearningplatform.service.QuizService;

@RestController
@RequestMapping("/api")
public class QuizController {
    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/modules/{moduleId}/quiz")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse createQuiz(
            @PathVariable Long moduleId,
            @Valid @RequestBody QuizCreateRequest request) {
        return new ApiIdResponse(quizService.createQuiz(request.teacherId(), moduleId,
                request.title(), request.description(), request.timeLimitSeconds()));
    }

    @PostMapping("/quizzes/{quizId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiIdResponse addQuestion(
            @PathVariable Long quizId,
            @Valid @RequestBody QuestionCreateRequest request) {
        return new ApiIdResponse(quizService.addQuestion(request.teacherId(), quizId,
                request.questionText(), request.type(), request.orderIndex(), request.options()));
    }

    @GetMapping("/quizzes/{quizId}/questions")
    public List<QuizQuestionResponse> getQuestions(
            @PathVariable Long quizId, @RequestParam Long studentId) {
        return quizService.getQuestionsForStudent(studentId, quizId);
    }

    @PostMapping("/quizzes/{quizId}/attempts")
    public QuizResultResponse takeQuiz(
            @PathVariable Long quizId,
            @Valid @RequestBody QuizAttemptRequest request) {
        return quizService.takeQuiz(request.studentId(), quizId, request.answers());
    }

    @GetMapping("/users/{studentId}/quiz-results")
    public List<QuizResultResponse> getStudentResults(@PathVariable Long studentId) {
        return quizService.getStudentResults(studentId);
    }

    @GetMapping("/quizzes/{quizId}/results")
    public List<QuizResultResponse> getQuizResults(
            @PathVariable Long quizId, @RequestParam Long teacherId) {
        return quizService.getQuizResults(teacherId, quizId);
    }
}
JAVA

write_file "$BASE/exception/GlobalExceptionHandler.java" <<'JAVA'
package ru.storgi.ormlearningplatform.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.storgi.ormlearningplatform.dto.api.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private ApiErrorResponse response(HttpStatus status, String message,
                                      String path, Map<String, String> errors) {
        return new ApiErrorResponse(Instant.now(), status.value(),
                status.getReasonPhrase(), message, path, errors);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleNotFound(ResourceNotFoundException ex,
                                           HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleBadRequest(IllegalArgumentException ex,
                                             HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleConflict(IllegalStateException ex,
                                           HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleValidation(MethodArgumentNotValidException ex,
                                             HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return response(HttpStatus.BAD_REQUEST, "Request validation failed",
                request.getRequestURI(), errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleConstraint(ConstraintViolationException ex,
                                             HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleUnreadable(HttpMessageNotReadableException ex,
                                             HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "Malformed JSON or invalid field value",
                request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiErrorResponse handleIntegrity(DataIntegrityViolationException ex,
                                            HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "Database constraint violation",
                request.getRequestURI(), Map.of());
    }
}
JAVA

echo "REST API source files created."
echo "Running Maven tests..."

./mvnw clean test

echo
echo "REST API installation completed."
