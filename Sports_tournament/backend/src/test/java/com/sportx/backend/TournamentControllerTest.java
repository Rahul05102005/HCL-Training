package com.sportx.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TournamentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void tournamentListPaginatesByDefaultWhenParametersAreOmitted() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(header().string("X-Page", "0"))
                .andExpect(header().string("X-Page-Size", "20"));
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
    void teamPlayerAndMatchListsSupportDatabasePaginationAndSorting() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments/1/teams").param("page", "0").param("size", "1")
                        .param("sort", "name").param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(header().string("X-Total-Elements", "4"));

        mockMvc.perform(get("/api/v1/teams/1/players").param("page", "0").param("size", "1")
                        .param("sort", "jerseyNumber").param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(header().string("X-Page", "0"));

        mockMvc.perform(get("/api/v1/tournaments/1/matches").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(header().string("X-Total-Elements", "3"));
    }

    @Test
    void invalidPaginationReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments").param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingTournamentTeamsReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments/999999/teams"))
                .andExpect(status().isNotFound());
    }

    @Test
    void openApiDocumentsRegisteredSportXRoutes() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value(org.hamcrest.Matchers.startsWith("3.")))
                .andExpect(jsonPath("$.paths['/api/v1/tournaments']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/auth/login']").exists());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.paths['/api/v1/tournaments/{id}'].patch.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/tournaments/{id}'].patch.parameters[?(@.name=='id')]").exists());

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void unsupportedAcceptHeaderReturnsNotAcceptable() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments").header("Accept", "application/xml"))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @org.springframework.transaction.annotation.Transactional
    void tournamentPatchUpdatesOnlyProvidedFields() throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var before = mapper.readTree(mockMvc.perform(get("/api/v1/tournaments/1"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("data");
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/tournaments/1")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Updated during API test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.description").value("Updated during API test"))
                .andExpect(jsonPath("$.data.name").value(before.path("name").asText()))
                .andExpect(jsonPath("$.data.maxTeams").value(before.path("maxTeams").asInt()))
                .andExpect(jsonPath("$.data.startDate").value(before.path("startDate").asText()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void tournamentDeleteRejectsResourcesWithRegisteredTeams() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/tournaments/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.message").exists());
    }
}
