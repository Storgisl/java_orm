package ru.storgi.ormlearningplatform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.storgi.ormlearningplatform.dto.api.TagResponse;
import ru.storgi.ormlearningplatform.service.CourseTagService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseTagController.class)
class CourseTagControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseTagService courseTagService;

    @Test
    void addsTagToCourse() throws Exception {
        when(courseTagService.addTag(10L, 20L))
                .thenReturn(new TagResponse(20L, "java"));

        mockMvc.perform(put("/api/courses/10/tags/20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.name").value("java"));

        verify(courseTagService).addTag(10L, 20L);
    }

    @Test
    void removesTagFromCourse() throws Exception {
        mockMvc.perform(delete("/api/courses/10/tags/20"))
                .andExpect(status().isNoContent());

        verify(courseTagService).removeTag(10L, 20L);
    }

    @Test
    void returnsCourseTags() throws Exception {
        when(courseTagService.getCourseTags(10L))
                .thenReturn(List.of(
                        new TagResponse(20L, "java"),
                        new TagResponse(21L, "hibernate")
                ));

        mockMvc.perform(get("/api/courses/10/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("java"))
                .andExpect(jsonPath("$[1].name").value("hibernate"));

        verify(courseTagService).getCourseTags(10L);
    }
}
