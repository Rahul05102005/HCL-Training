package com.hcl.day38;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;

    public JwtService(@Value("${library.signing-key}") String secret) {
        key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    String issue(String username, long seconds) {
        return Jwts.builder().subject(username).id(UUID.randomUUID().toString())
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + seconds * 1000))
                .signWith(key).compact();
    }

    String subject(String token) {
        var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        if (claims.getExpiration() == null || claims.getSubject() == null) {
            throw new IllegalArgumentException("Missing token claims");
        }
        return claims.getSubject();
    }
}
