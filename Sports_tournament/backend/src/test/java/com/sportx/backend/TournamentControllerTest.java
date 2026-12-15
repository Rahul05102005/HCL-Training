package com.sportx.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TournamentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void tournamentListKeepsLegacyResponseWhenPaginationIsNotRequested() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(header().doesNotExist("X-Total-Count"));
    }

    @Test
    void tournamentListSupportsOptInPagination() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(header().string("X-Page", "0"))
                .andExpect(header().string("X-Page-Size", "1"));
    }

    @Test
    void invalidPaginationReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments").param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void openApiDocumentsRegisteredSportXRoutes() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value(org.hamcrest.Matchers.startsWith("3.")))
                .andExpect(jsonPath("$.paths['/api/v1/tournaments']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/auth/login']").exists());

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }
}
