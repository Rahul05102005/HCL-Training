package com.hcl.day35;

import com.sportx.backend.SportXBackendApplication;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import com.sportx.backend.repository.*;
import com.sportx.backend.service.MatchResponseMapper;
import com.sportx.backend.service.TournamentService;
import org.springframework.boot.test.mock.mockito.SpyBean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes=SportXBackendApplication.class)
@AutoConfigureMockMvc
class TournamentManagementTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @org.springframework.beans.factory.annotation.Value("${sportx.seeder.demo-password}") String password;

    @DynamicPropertySource
    static void key(DynamicPropertyRegistry config) {
        byte[] bytes = new byte[32];
        new java.security.SecureRandom().nextBytes(bytes);
        config.add("sportx.jwt.secret", () -> java.util.Base64.getEncoder().encodeToString(bytes));
    }

    private String signIn() throws Exception {
        var login = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content(mapper.writeValueAsBytes(Map.of("username","admin","password",password))))
                .andExpect(status().isOk()).andReturn();
        return "Bearer " + mapper.readTree(login.getResponse().getContentAsByteArray())
                .path("data").path("accessToken").asText();
    }

    private static final String path = "/api/v1/tournaments";
    @SpyBean MatchResponseMapper matchMapper;

    @Test
    void demonstrateTournamentManagement() throws Exception {
        String token = signIn();
        mvc.perform(get("/v3/api-docs")).andExpect(jsonPath("$.paths['/api/v1/tournaments']").exists());
        mvc.perform(get(path).param("size","1").param("sort","name")).andExpect(status().isOk())
                .andExpect(header().exists("X-Total-Elements"));
        mvc.perform(post(path).header("Authorization", token).contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(path+"/1").header("Authorization",token)).andExpect(status().isConflict());
        mvc.perform(get(path+"/1")).andExpect(status().isOk());
        mvc.perform(get(path).param("size","101")).andExpect(status().isBadRequest());
        mvc.perform(get(path).param("sort","privateField")).andExpect(status().isBadRequest());
    }

    private long create(String token) throws Exception {
        var response = mvc.perform(post(path).header("Authorization", token).contentType("application/json")
                .content("""
                        {"name":"Schedule Lab","sportId":1,"format":"ROUND_ROBIN","startDate":"2035-06-01",
                         "endDate":"2035-06-08","minTeams":2,"maxTeams":4}
                        """))
                .andExpect(status().isCreated()).andExpect(header().exists("Location")).andReturn();
        return mapper.readTree(response.getResponse().getContentAsByteArray()).at("/data/id").asLong();
    }

    @Test
    void combinedFilters() throws Exception {
        String token = signIn();
        long id = create(token);
        mvc.perform(get(path).param("search", "Schedule Lab").param("status", "cancelled"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(get(path).param("search", "Schedule Lab").param("status", "upcoming"))
                .andExpect(jsonPath("$.data[0].name").value("Schedule Lab"));
        mvc.perform(get(path).param("status", "bad")).andExpect(status().isBadRequest());
        mvc.perform(delete(path + "/" + id).header("Authorization", token)).andExpect(status().isNoContent());
    }

    @Test
    void scheduleRollsBackThenRetries(@Autowired TournamentService service,
            @Autowired TournamentRepository tournaments, @Autowired FixtureRepository fixtures,
            @Autowired MatchRepository matches) throws Exception {
        String token = signIn();
        long id = create(token);
        for (String name : java.util.List.of("Amber", "Blue", "Coral")) {
            mvc.perform(post("/api/v1/teams").header("Authorization", token).contentType("application/json")
                    .content(mapper.writeValueAsBytes(Map.of("name", name, "collegeName", "Campus", "tournamentId", id))))
                    .andExpect(status().isCreated());
        }
        mvc.perform(patch(path + "/" + id).header("Authorization", token).contentType("application/json")
                .content("""
                        {"maxTeams":2,"name":"Rejected"}
                        """)).andExpect(status().isConflict());
        assertEquals("Schedule Lab", tournaments.findById(id).orElseThrow().getName());

        long beforeFixtures = fixtures.count();
        long beforeMatches = matches.count();
        doAnswer(call -> {
            assertEquals(beforeFixtures + 1, fixtures.count());
            assertEquals(beforeMatches + 1, matches.count());
            throw new IllegalStateException("Injected after both inserts");
        }).when(matchMapper).toMatchResponse(any());
        var failure = assertThrows(IllegalStateException.class, () -> service.generateFixtures(id));
        assertEquals("Injected after both inserts", failure.getMessage());
        assertEquals(beforeFixtures, fixtures.count());
        assertEquals(beforeMatches, matches.count());
        assertEquals("UPCOMING", tournaments.findById(id).orElseThrow().getStatus());

        doCallRealMethod().when(matchMapper).toMatchResponse(any());
        String generate = path + "/" + id + "/fixtures/generate";
        mvc.perform(post(generate).header("Authorization", token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3));
        mvc.perform(post(generate).header("Authorization", token)).andExpect(status().isConflict());
        assertEquals(beforeFixtures + 3, fixtures.count());
        assertEquals(beforeMatches + 3, matches.count());
        assertEquals("ONGOING", tournaments.findById(id).orElseThrow().getStatus());
    }
}
