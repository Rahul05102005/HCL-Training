package com.sportx.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportx.backend.dto.auth.LoginRequest;
import com.sportx.backend.dto.auth.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testLoginSuccessWithSeededAdmin() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.user.username").value("admin"))
                .andExpect(jsonPath("$.data.user.role").value("ROLE_ADMIN"));
    }

    @Test
    void testLoginBadCredentials() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin", "wrongpassword");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void testRegisterNewUser() throws Exception {
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("newcoach2026")
                .email("coach@kongu.edu")
                .password("securePass123")
                .fullName("Coach Arunkumar")
                .phone("+91 94444 11223")
                .role("ROLE_ORGANIZER")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.user.username").value("newcoach2026"));
    }

    @Test
    void registrationCannotAssignAdministratorRole() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("selfmadeadmin")
                .email("selfmadeadmin@example.com")
                .password("securePass123")
                .fullName("Self Made Admin")
                .role("ROLE_ADMIN")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformedRegistrationReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The request contains invalid or malformed data."));
    }

    @Test
    void duplicateUsernameReturnsConflict() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("admin")
                .email("another-admin@example.com")
                .password("securePass123")
                .fullName("Duplicate Admin")
                .role("ROLE_ORGANIZER")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username is already taken"));
    }

    @Test
    void currentUserRequiresAuthentication() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rotateAndRevoke() throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var response = mockMvc.perform(post("/api/v1/auth/login")
                .contentType("application/json")
                .content(mapper.writeValueAsString(java.util.Map.of("username","admin","password","password123"))))
                .andExpect(status().isOk()).andReturn().getResponse();
        var pair = mapper.readTree(response.getContentAsByteArray()).path("data");
        var refresh = pair.path("refreshToken").asText();
        String body = mapper.writeValueAsString(java.util.Map.of("refreshToken",refresh));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/auth/me")
                .header("Authorization","Bearer " + refresh)).andExpect(status().isUnauthorized());
        var next = mockMvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn().getResponse();
        mockMvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body))
                .andExpect(status().isUnauthorized());
        var rotated = mapper.readTree(next.getContentAsByteArray()).path("data").path("refreshToken").asText();
        String logout = mapper.writeValueAsString(java.util.Map.of("refreshToken",rotated));
        mockMvc.perform(post("/api/v1/auth/logout").contentType("application/json").content(logout))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(logout))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void unassignedRefereeCannotScoreOrAssignRoles() throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var registration = java.util.Map.of("username", "newreferee", "email", "referee@example.test",
                "password", "training-only", "fullName", "Review Referee", "role", "REFEREE");
        var response = mockMvc.perform(post("/api/v1/auth/register").contentType("application/json")
                .content(mapper.writeValueAsBytes(registration))).andExpect(status().isCreated())
                .andReturn().getResponse();
        var data = mapper.readTree(response.getContentAsByteArray()).path("data");
        String bearer = "Bearer " + data.path("accessToken").asText();
        mockMvc.perform(post("/api/v1/matches/1/score-events").header("Authorization", bearer)
                .contentType("application/json").content(mapper.writeValueAsBytes(
                        java.util.Map.of("teamId", 1, "eventType", "GOAL", "minuteOccurred", 10))))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .put("/api/v1/users/1/role").header("Authorization", bearer).contentType("application/json")
                .content(mapper.writeValueAsBytes(java.util.Map.of("role","ROLE_VIEWER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @org.springframework.security.test.context.support.WithUserDetails("admin")
    @org.springframework.transaction.annotation.Transactional
    void adminCanAssignTeamManager() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .put("/api/v1/users/4/role").contentType("application/json")
                .content(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsBytes(
                        java.util.Map.of("role","ROLE_TEAM_MANAGER"))))
                .andExpect(status().isNoContent());
    }
}
