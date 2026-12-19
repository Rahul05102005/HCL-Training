package com.sportx.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportx.backend.dto.match.FixtureCreateRequest;
import com.sportx.backend.dto.match.ScoreEventRequest;
import com.sportx.backend.dto.team.PlayerCreateRequest;
import com.sportx.backend.dto.team.TeamCreateRequest;
import com.sportx.backend.dto.tournament.TournamentCreateRequest;
import com.sportx.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SportXQualityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    @WithUserDetails("admin")
    void invalidTournamentTeamAndScoreBodiesReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("name")));
        mockMvc.perform(post("/api/v1/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"collegeName\":\"North College\",\"tournamentId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("name")));
        mockMvc.perform(post("/api/v1/matches/1/finalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"homeScore\":-1,\"awayScore\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("homeScore")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidTournamentDateRangeReturnsFieldError() throws Exception {
        TournamentCreateRequest request = TournamentCreateRequest.builder()
                .name("Invalid date range")
                .sportId(1L)
                .format("ROUND_ROBIN")
                .startDate(LocalDate.now().plusDays(7))
                .endDate(LocalDate.now().plusDays(2))
                .minTeams(4)
                .maxTeams(8)
                .build();
        mockMvc.perform(post("/api/v1/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("endDate"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("End date must be on or after start date."));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void tournamentUnsupportedContentTypeReturns415() throws Exception {
        mockMvc.perform(post("/api/v1/tournaments").contentType(MediaType.TEXT_PLAIN).content("tournament"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidPlayerJerseyNumberReturnsValidationProblemDetails() throws Exception {
        PlayerCreateRequest invalid = PlayerCreateRequest.builder()
                .fullName("Invalid Jersey Player")
                .jerseyNumber(0)
                .position("Forward")
                .contactEmail("invalid.jersey@college.edu")
                .build();

        mockMvc.perform(post("/api/v1/teams/1/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("jerseyNumber"))
                .andExpect(jsonPath("$.details", hasItem(containsString("jerseyNumber"))));
    }

    @Test
    @WithUserDetails("player1")
    void playerRoleIsForbiddenFromCreatingTournament() throws Exception {
        TournamentCreateRequest request = TournamentCreateRequest.builder()
                .name("Unauthorized Player Tournament")
                .sportId(1L)
                .format("ROUND_ROBIN")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .minTeams(4)
                .maxTeams(8)
                .build();

        mockMvc.perform(post("/api/v1/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void missingResourcesReturnNotFoundProblemDetails() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments/99999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Resource Not Found"));

        mockMvc.perform(get("/api/v1/matches/99999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void matchStatusAndTeamSearchFilteringWorkWithPagination() throws Exception {
        mockMvc.perform(get("/api/v1/tournaments/1/matches")
                        .param("status", "LIVE")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].matchStatus").value("LIVE"))
                .andExpect(header().string("X-Total-Elements", "1"));

        mockMvc.perform(get("/api/v1/tournaments/1/matches")
                        .param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"));

        mockMvc.perform(get("/api/v1/tournaments/1/teams")
                        .param("search", "BIT")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].shortName").value("BIT"));
    }

    @Test
    @WithMockUser(roles = "REFEREE")
    @Transactional
    void completedMatchRejectsAdditionalScoreEvents() throws Exception {
        ScoreEventRequest event = ScoreEventRequest.builder()
                .teamId(1L)
                .eventType("GOAL")
                .minuteOccurred(90)
                .build();

        // Match 1 is seeded as COMPLETED in DataSeeder
        mockMvc.perform(post("/api/v1/matches/1/score-events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(event)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("completed match")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @Transactional
    void createFixtureDetectsRefereeDoubleBookingAndReturnsCreatedThenConflict() throws Exception {
        LocalDateTime slot = LocalDateTime.now().plusDays(4).withHour(14).withMinute(0).withSecond(0).withNano(0);
        // Tournament 1 runs up to +10 days; seeded match 3 is at +1 day 16:00, so +4 days is conflict-free.
        FixtureCreateRequest first = FixtureCreateRequest.builder()
                .tournamentId(1L)
                .homeTeamId(1L)
                .awayTeamId(2L)
                .venueId(1L)
                .refereeId(3L)
                .scheduledTime(slot)
                .roundName("Test Round A")
                .build();

        mockMvc.perform(post("/api/v1/fixtures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.roundName").value("Test Round A"));

        // Different teams and different venue, same referee within 1 hour -> 409 Conflict
        FixtureCreateRequest refereeClash = FixtureCreateRequest.builder()
                .tournamentId(1L)
                .homeTeamId(3L)
                .awayTeamId(4L)
                .venueId(2L)
                .refereeId(3L)
                .scheduledTime(slot.plusMinutes(45))
                .roundName("Test Round B")
                .build();

        mockMvc.perform(post("/api/v1/fixtures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refereeClash)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("Referee conflict")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @Transactional
    void duplicateFixtureGenerationReturnsConflict() throws Exception {
        // Tournament 1 already has fixtures seeded
        mockMvc.perform(post("/api/v1/tournaments/1/fixtures/generate"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("already been generated")));
    }

    @Test
    @WithUserDetails("admin")
    @Transactional
    void createAndDeleteEmptyTournamentReturns201Then204() throws Exception {
        TournamentCreateRequest create = TournamentCreateRequest.builder()
                .name("Temporary Delete Test Cup")
                .sportId(1L)
                .format("ROUND_ROBIN")
                .startDate(LocalDate.now().plusDays(2))
                .endDate(LocalDate.now().plusDays(6))
                .minTeams(4)
                .maxTeams(8)
                .build();

        var createdResponse = mockMvc.perform(post("/api/v1/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse();

        Long createdId = objectMapper.readTree(createdResponse.getContentAsString()).path("data").path("id").asLong();
        mockMvc.perform(get("/api/v1/tournaments/" + createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(createdId.intValue()));
        org.junit.jupiter.api.Assertions.assertEquals(
                "/api/v1/tournaments/" + createdId, createdResponse.getHeader("Location"));

        String replacement = objectMapper.writeValueAsString(create)
                .replace("Temporary Delete Test Cup", "Day 28 Updated Cup");
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/v1/tournaments/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replacement))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Day 28 Updated Cup"));
        mockMvc.perform(get("/api/v1/tournaments"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/v1/tournaments/" + createdId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/tournaments/" + createdId))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails("admin")
    @Transactional
    void registerTeamAndAddPlayerReturn201() throws Exception {
        TeamCreateRequest team = TeamCreateRequest.builder()
                .name("PSG Junior XI")
                .shortName("PSGJ")
                .collegeName("PSG College of Technology")
                .tournamentId(2L)
                .build();

        String teamResponse = mockMvc.perform(post("/api/v1/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(team)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.shortName").value("PSGJ"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long teamId = objectMapper.readTree(teamResponse).path("data").path("id").asLong();

        PlayerCreateRequest player = PlayerCreateRequest.builder()
                .fullName("Aravind Swaminathan")
                .jerseyNumber(18)
                .position("All-Rounder")
                .studentRollNo("22CS501")
                .contactEmail("aravind@psgtech.edu")
                .isCaptain(true)
                .build();

        mockMvc.perform(post("/api/v1/teams/" + teamId + "/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(player)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.jerseyNumber").value(18));
    }

    @Test
    void lazyRoleEntityGraphLoadsUserRoleCleanly() {
        var admin = userRepository.findByUsername("admin");
        assertTrue(admin.isPresent());
        assertEquals("ROLE_ADMIN", admin.get().getRole().getName());
    }

    @Test
    void openApiSpecExposesDtoSchemas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.PlayerCreateRequest").exists())
                .andExpect(jsonPath("$.components.schemas.TournamentCreateRequest").exists())
                .andExpect(jsonPath("$.components.schemas.StandingResponseDto").exists());
    }

    @Test
    void playerSearchAndEligibilityFilteringWorkWithPagination() throws Exception {
        mockMvc.perform(get("/api/v1/teams/1/players")
                        .param("search", "Karthik")
                        .param("eligible", "true")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].fullName").value("Karthik Subramanian"))
                .andExpect(header().string("X-Total-Elements", "1"));

        mockMvc.perform(get("/api/v1/teams/1/players")
                        .param("eligible", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void corsAllowsLocalhostAnd127001OriginsAndRejectsUnknownOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5173"));

        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void actuatorHealthIsAccessibleAndSensitiveActuatorEndpointsAreNotExposed() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/env"))
                .andExpect(status().isUnauthorized());
    }
}
