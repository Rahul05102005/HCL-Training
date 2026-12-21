package com.hcl.day38;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="BOOKS_ADMIN_PASSWORD=test-admin-only")
@AutoConfigureMockMvc
class JwtFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JwtService jwt;

    @DynamicPropertySource
    static void config(DynamicPropertyRegistry registry) {
        String key = JwtServiceTest.key();
        registry.add("library.signing-key", () -> key);
    }

    private LoginResponse exchange(String path, Object request) throws Exception {
        var result = mvc.perform(post("/auth/" + path).contentType("application/json")
                .content(mapper.writeValueAsBytes(request))).andExpect(status().isOk()).andReturn();
        return mapper.readValue(result.getResponse().getContentAsByteArray(), LoginResponse.class);
    }

    @Test
    void tokensAndRevocation() throws Exception {
        var pair = exchange("login", new LoginRequest("admin","test-admin-only"));
        String access = pair.accessToken();
        mvc.perform(get("/books").header("Authorization","Bearer " + access)).andExpect(status().isOk());
        int index = access.lastIndexOf('.') + 1;
        String changed = access.substring(0,index) + (access.charAt(index)=='a'?'b':'a') + access.substring(index+1);
        for (String invalid : java.util.List.of("broken", changed, jwt.issue("admin",-10), pair.refreshToken())) {
            mvc.perform(get("/books").header("Authorization","Bearer " + invalid)).andExpect(status().isUnauthorized());
        }
        var next = exchange("refresh", new AuthController.Grant(pair.refreshToken()));
        mvc.perform(post("/auth/logout").contentType("application/json")
                .content(mapper.writeValueAsBytes(new AuthController.Grant(next.refreshToken()))))
                .andExpect(status().isNoContent());
        for (String token : java.util.List.of(pair.refreshToken(), next.refreshToken(),"invalid")) {
            mvc.perform(post("/auth/refresh").contentType("application/json")
                    .content(mapper.writeValueAsBytes(new AuthController.Grant(token))))
                    .andExpect(status().isUnauthorized());
        }
    }
}
