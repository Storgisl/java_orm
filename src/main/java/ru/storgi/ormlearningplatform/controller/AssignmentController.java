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
