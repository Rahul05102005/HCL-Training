package com.hcl.day37;

import com.hcl.books.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="BOOKS_ADMIN_PASSWORD=test-admin-only")
@AutoConfigureMockMvc
class AuthorizationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @Test
    void rolesAndPasswordHash() throws Exception {
        mvc.perform(get("/books")).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/register").contentType("application/json").content("""
                {"username":"reader","password":"reader-test-only"}
                """)).andExpect(status().isCreated());
        var hash = users.findByUsername("reader").orElseThrow().getPasswordHash();
        assertNotEquals("reader-test-only",hash);
        assertTrue(encoder.matches("reader-test-only",hash));
        mvc.perform(get("/books").with(httpBasic("reader","reader-test-only"))).andExpect(status().isOk());
        mvc.perform(get("/admin/accounts/count").with(httpBasic("reader","reader-test-only"))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/accounts/count").with(httpBasic("admin","test-admin-only"))).andExpect(status().isOk());
    }
}
