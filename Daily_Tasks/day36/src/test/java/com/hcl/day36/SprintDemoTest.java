package com.hcl.day36;

import com.sportx.backend.SportXBackendApplication;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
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
class SprintDemoTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @org.springframework.beans.factory.annotation.Value("${sportx.seeder.demo-password}") String password;

    @DynamicPropertySource
    static void key(DynamicPropertyRegistry config) {
        byte[] bytes = new byte[32];
        new java.security.SecureRandom().nextBytes(bytes);
        config.add("sportx.jwt.secret", () -> java.util.Base64.getEncoder().encodeToString(bytes));
    }

    @Test
    void demonstrateTournamentManagement() throws Exception {
        String path = "/api/v1/tournaments";
        mvc.perform(get("/v3/api-docs")).andExpect(jsonPath("$.paths['/api/v1/tournaments']").exists());
        mvc.perform(get(path).param("size","1").param("sort","name")).andExpect(status().isOk())
                .andExpect(header().exists("X-Total-Elements"));
        var login = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content(mapper.writeValueAsBytes(Map.of("username","admin","password",password))))
                .andExpect(status().isOk()).andReturn();
        String token = "Bearer " + mapper.readTree(login.getResponse().getContentAsByteArray())
                .path("data").path("accessToken").asText();
        mvc.perform(post(path).header("Authorization", token).contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        var start = java.time.LocalDate.now().plusDays(10);
        var cup = Map.of("name","Sprint Cup", "sportId",1, "format","ROUND_ROBIN",
                "startDate",start, "endDate",start.plusDays(4), "minTeams",4, "maxTeams",8);
        var created = mvc.perform(post(path).header("Authorization",token).contentType("application/json")
                .content(mapper.writeValueAsBytes(cup))).andExpect(status().isCreated()).andReturn();
        String url = created.getResponse().getHeader("Location");
        mvc.perform(patch(url).header("Authorization",token).contentType("application/json")
                .content(mapper.writeValueAsBytes(Map.of("name","Updated Cup")))).andExpect(status().isOk());
        mvc.perform(get(url)).andExpect(jsonPath("$.data.name").value("Updated Cup"));
        mvc.perform(delete(url).header("Authorization",token)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }
}
