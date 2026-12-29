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
