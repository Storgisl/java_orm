package ru.storgi.ormlearningplatform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.storgi.ormlearningplatform.service.QuizService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuizController.class)
class QuizControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuizService quizService;

    @Test
    void createQuizShouldReturnCreated() throws Exception {
        when(quizService.createQuiz(
                10L, 20L, "Java basics", "Basic Java questions", 600
        )).thenReturn(400L);

        mockMvc.perform(post("/api/modules/20/quiz")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "teacherId": 10,
                                    "title": "Java basics",
                                    "description": "Basic Java questions",
                                    "timeLimitSeconds": 600
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(400));

        verify(quizService).createQuiz(
                10L, 20L, "Java basics", "Basic Java questions", 600
        );
    }

    @Test
    void createQuizShouldRejectInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/modules/20/quiz")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.teacherId").exists())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.timeLimitSeconds").exists());

        verifyNoInteractions(quizService);
    }
}
