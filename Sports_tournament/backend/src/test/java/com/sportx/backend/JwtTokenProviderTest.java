package com.sportx.backend;

import com.sportx.backend.security.JwtTokenProvider;
import com.sportx.backend.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        provider = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider, "jwtSecret", "U3BvcnRYLWxvY2FsLWRldmVsb3BtZW50LW9ubHkta2V5LTIwMjY=");
        ReflectionTestUtils.setField(provider, "jwtExpirationMs", 300_000L);
    }

    @Test
    void generatesValidatesAndParsesAccessTokenAndRejectsTamperedTokens() {
        UserPrincipal principal = new UserPrincipal(
                1L, "organizer1", "org@sportx.test", "hash",
                List.of(new SimpleGrantedAuthority("ROLE_ORGANIZER")), true
        );
        var authentication = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        String token = provider.generateToken(authentication);

        assertTrue(provider.validateToken(token));
        assertEquals("organizer1", provider.getUsernameFromJwt(token));
        assertEquals(300_000L, provider.getExpirationMs());

        assertFalse(provider.validateToken(token + "tampered"));
        assertFalse(provider.validateToken("not-a-jwt"));
        assertFalse(provider.validateToken(""));
    }
}
