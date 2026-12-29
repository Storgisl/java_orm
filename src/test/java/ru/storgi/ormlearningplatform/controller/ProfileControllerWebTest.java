package ru.storgi.ormlearningplatform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.storgi.ormlearningplatform.dto.api.ProfileResponse;
import ru.storgi.ormlearningplatform.exception.ResourceNotFoundException;
import ru.storgi.ormlearningplatform.service.ProfileService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
class ProfileControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProfileService profileService;

    @Test
    void createProfileShouldReturnCreated() throws Exception {
        when(profileService.createProfile(
                7L, "Developer profile",
                "https://example.test/avatar.png", "+48123456789"
        )).thenReturn(new ProfileResponse(
                11L, 7L, "Developer profile",
                "https://example.test/avatar.png", "+48123456789"
        ));

        mockMvc.perform(post("/api/users/7/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "bio": "Developer profile",
                                    "avatarUrl": "https://example.test/avatar.png",
                                    "phone": "+48123456789"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.userId").value(7));

        verify(profileService).createProfile(
                7L, "Developer profile",
                "https://example.test/avatar.png", "+48123456789"
        );
    }

    @Test
    void createProfileShouldReturnNotFoundForMissingUser() throws Exception {
        when(profileService.createProfile(
                999L, "Bio", null, null
        )).thenThrow(new ResourceNotFoundException(
                "Пользователь с ID 999 не найден"));

        mockMvc.perform(post("/api/users/999/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "bio": "Bio"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Пользователь с ID 999 не найден"));

        verify(profileService).createProfile(999L, "Bio", null, null);
    }
}
