package ru.storgi.ormlearningplatform.controller;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.storgi.ormlearningplatform.service.AssignmentService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssignmentController.class)
class AssignmentControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssignmentService assignmentService;

    @Test
    void createAssignmentShouldReturnCreated() throws Exception {
        when(assignmentService.createAssignment(
                10L,
                20L,
                "Java homework",
                "Solve exercises",
                Instant.parse("2027-01-15T12:00:00Z"),
                new BigDecimal("100")
        )).thenReturn(300L);

        mockMvc.perform(post("/api/lessons/20/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "teacherId": 10,
                                    "title": "Java homework",
                                    "description": "Solve exercises",
                                    "dueAt": "2027-01-15T12:00:00Z",
                                    "maxScore": 100
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(300));

        verify(assignmentService).createAssignment(
                10L,
                20L,
                "Java homework",
                "Solve exercises",
                Instant.parse("2027-01-15T12:00:00Z"),
                new BigDecimal("100")
        );
    }

    @Test
    void createAssignmentShouldRejectInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/lessons/20/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.teacherId").exists())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.maxScore").exists());

        verifyNoInteractions(assignmentService);
    }
}
