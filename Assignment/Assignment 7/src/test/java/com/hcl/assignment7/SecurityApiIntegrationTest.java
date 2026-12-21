package com.hcl.assignment7;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.assignment7.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest @AutoConfigureMockMvc
class SecurityApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Value("${app.jwt.secret}") String secret;

    @Test void publicHelloNeedsNoToken() throws Exception {
        mvc.perform(get("/api/public/hello")).andExpect(status().isOk()).andExpect(jsonPath("$.message").exists());
    }
    @Test void adminCanLoginAndOpenAdminDashboard() throws Exception {
        String token = login("admin.demo", "Admin@123");
        mvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + token)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
    }
    @Test void studentCanLoginAndOpenStudentDashboard() throws Exception {
        String token = login("student.demo", "Student@123");
        mvc.perform(get("/api/student/dashboard").header("Authorization", "Bearer " + token)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("STUDENT"));
    }
    @Test void studentCannotOpenAdminDashboard() throws Exception {
        String token = login("student.demo", "Student@123");
        mvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
    }
    @Test void protectedRouteWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/student/dashboard")).andExpect(status().isUnauthorized());
    }
    @Test void invalidAndExpiredTokensReturn401() throws Exception {
        mvc.perform(get("/api/student/dashboard").header("Authorization", "Bearer not.a.valid.jwt")).andExpect(status().isUnauthorized());
        String[] validParts = login("student.demo", "Student@123").split("\\.");
        String changedSignature = (validParts[2].charAt(0) == 'A' ? "B" : "A") + validParts[2].substring(1);
        String tampered = validParts[0] + "." + validParts[1] + "." + changedSignature;
        mvc.perform(get("/api/student/dashboard").header("Authorization", "Bearer " + tampered)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/student/dashboard").header("Authorization", "Bearer " + expiredToken("student.demo", "STUDENT"))).andExpect(status().isUnauthorized());
    }
    @Test void registrationHashesPasswordAndCreatesStudentRole() throws Exception {
        String username = "new.student";
        users.findByUsername(username).ifPresent(users::delete);
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"Training@123\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("STUDENT"));
        var saved = users.findByUsername(username).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(saved.getPasswordHash()).isNotEqualTo("Training@123").startsWith("$2");
    }
    @Test void invalidRegistrationRequestReturns400() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"x\",\"password\":\"short\"}")).andExpect(status().isBadRequest());
    }
    private String login(String username, String password) throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty()).andReturn().getResponse().getContentAsString();
        JsonNode body = json.readTree(response);
        return body.get("accessToken").asText();
    }
    private String expiredToken(String username, String role) {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        Date now = new Date(System.currentTimeMillis() - 10_000);
        return Jwts.builder().subject(username).claim("role", role).issuedAt(new Date(now.getTime() - 10_000))
                .expiration(now).signWith(key).compact();
    }
}
