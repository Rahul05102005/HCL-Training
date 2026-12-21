package com.hcl.day38;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    static String key() {
        byte[] bytes = new byte[32];
        new java.security.SecureRandom().nextBytes(bytes);
        return java.util.Base64.getEncoder().encodeToString(bytes);
    }

    @Test
    void rejectsExpiredAndForeignTokens() {
        var jwt = new JwtService(key());
        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> jwt.subject(jwt.issue("reader", -10)));
        assertThrows(io.jsonwebtoken.JwtException.class, () -> jwt.subject(new JwtService(key()).issue("reader", 300)));
    }
}
