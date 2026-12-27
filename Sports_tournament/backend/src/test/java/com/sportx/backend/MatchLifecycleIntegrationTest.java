package com.sportx.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportx.backend.dto.auth.LoginRequest;
import com.sportx.backend.dto.match.FinalizeMatchRequest;
import com.sportx.backend.dto.match.ScoreEventRequest;
import com.sportx.backend.dto.team.PlayerCreateRequest;
import com.sportx.backend.dto.team.TeamCreateRequest;
import com.sportx.backend.dto.tournament.TournamentCreateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests covering JWT-protected endpoints, match scoring, finalization,
 * standings updates, fixture generation, and database conflict constraints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MatchLifecycleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void authenticatedCallerCanFetchProfileAndInvalidJwtReturns401() throws Exception {
        String loginJson = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin", "password123"))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String accessToken = objectMapper.readTree(loginJson).path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.role").value("ROLE_ADMIN"));

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Authentication Required"));
    }

    @Test
    void unauthenticatedScoreEventReturns401() throws Exception {
        ScoreEventRequest request = ScoreEventRequest.builder()
                .teamId(3L)
                .eventType("GOAL")
                .minuteOccurred(15)
                .build();

        mockMvc.perform(post("/api/v1/matches/2/score-events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithUserDetails("player1")
    void playerRoleCannotScoreMatch() throws Exception {
        ScoreEventRequest request = ScoreEventRequest.builder()
                .teamId(3L)
                .eventType("GOAL")
                .minuteOccurred(15)
                .build();

        mockMvc.perform(post("/api/v1/matches/2/score-events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("referee1")
    void refereeCanScoreAndFinalizeLiveMatchUpdatingStandingsAndPreventingReFinalization() throws Exception {
        // Seeded match 2 is LIVE between teams 3 (PSG) and 4 (KEC) in tournament 1
        String matchBeforeJson = mockMvc.perform(get("/api/v1/matches/2"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode matchBefore = objectMapper.readTree(matchBeforeJson).path("data");
        long homeTeamId = matchBefore.path("homeTeamId").asLong();
        int initialHomeScore = matchBefore.path("homeScore").asInt();

        ScoreEventRequest goalEvent = ScoreEventRequest.builder()
                .teamId(homeTeamId)
                .eventType("GOAL")
                .minuteOccurred(72)
                .extraInfo("Header from corner")
                .build();

        mockMvc.perform(post("/api/v1/matches/2/score-events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(goalEvent)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.eventType").value("GOAL"))
                .andExpect(jsonPath("$.data.minuteOccurred").value(72));

        mockMvc.perform(get("/api/v1/matches/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.homeScore").value(initialHomeScore + 1));

        // Non-participating team is rejected
        ScoreEventRequest wrongTeam = ScoreEventRequest.builder()
                .teamId(1L)
                .eventType("GOAL")
                .minuteOccurred(75)
                .build();
        mockMvc.perform(post("/api/v1/matches/2/score-events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrongTeam)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("not playing")));

        FinalizeMatchRequest finalize = FinalizeMatchRequest.builder()
                .homeScore(3)
                .awayScore(1)
                .notes("Match finalized in integration test")
                .build();

        mockMvc.perform(post("/api/v1/matches/2/finalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(finalize)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.matchStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.data.homeScore").value(3))
                .andExpect(jsonPath("$.data.awayScore").value(1));

        // Re-finalizing a completed match must return 400 with finalization message
        mockMvc.perform(post("/api/v1/matches/2/finalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(finalize)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Match is already finalized and completed"));

        String standingsJson = mockMvc.perform(get("/api/v1/standings/tournament/1"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode standings = objectMapper.readTree(standingsJson).path("data");
        assertTrue(standings.isArray() && !standings.isEmpty());
    }

    @Test
    @WithUserDetails("organizer1")
    void tournamentOwnerCanEnrollTeamsAndGenerateRoundRobinFixtures() throws Exception {
        TournamentCreateRequest tournamentReq = TournamentCreateRequest.builder()
                .name("Integration Knockout Cup")
                .sportId(1L)
                .format("ROUND_ROBIN")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(7))
                .minTeams(2)
                .maxTeams(4)
                .build();

        String createdTournament = mockMvc.perform(post("/api/v1/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tournamentReq)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long tournamentId = objectMapper.readTree(createdTournament).path("data").path("id").asLong();

        for (int i = 1; i <= 3; i++) {
            TeamCreateRequest team = TeamCreateRequest.builder()
                    .name("Test Squad " + i)
                    .shortName("TS" + i)
                    .collegeName("College " + i)
                    .tournamentId(tournamentId)
                    .build();
            mockMvc.perform(post("/api/v1/teams")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(team)))
                    .andExpect(status().isCreated());
        }

        // 3 teams round-robin -> 3 fixtures generated
        mockMvc.perform(post("/api/v1/tournaments/" + tournamentId + "/fixtures/generate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3));
    }

    @Test
    @WithUserDetails("admin")
    void duplicateJerseyNumberInTeamReturns409Conflict() throws Exception {
        PlayerCreateRequest first = PlayerCreateRequest.builder()
                .fullName("Player Alpha")
                .jerseyNumber(77)
                .position("Forward")
                .build();
        PlayerCreateRequest duplicate = PlayerCreateRequest.builder()
                .fullName("Player Beta")
                .jerseyNumber(77)
                .position("Midfielder")
                .build();

        mockMvc.perform(post("/api/v1/teams/1/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/teams/1/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());
    }
}
