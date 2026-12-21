package com.sportx.backend.security;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.*;
import java.util.*;

@Entity
@Table(name = "refresh_grants")
class RefreshGrant {
    @Id @Column(length = 64) String digest;
    @Column(length = 100) String username;
    long expiresAt;
}

interface GrantRepository extends JpaRepository<RefreshGrant, String> {
    @Modifying
    @Query("delete from RefreshGrant g where g.digest = :digest and g.expiresAt > :now")
    int consume(String digest, long now);

    @Modifying
    @Query("delete from RefreshGrant g where g.expiresAt <= :now")
    void purge(long now);
}

@Service
@Transactional
@RequiredArgsConstructor
public class RefreshGrants {
    private final GrantRepository grants;
    private final SecureRandom random = new SecureRandom();

    @org.springframework.beans.factory.annotation.Value("${sportx.jwt.refresh-expiration-ms:604800000}")
    private long lifetime;

    public String issue(String username) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        var grant = new RefreshGrant();
        grant.digest = digest(token);
        grant.username = username;
        grant.expiresAt = System.currentTimeMillis() + lifetime;
        grants.purge(System.currentTimeMillis());
        grants.save(grant);
        return token;
    }

    public String consume(String token) {
        String hash = digest(token);
        var grant = grants.findById(hash).orElseThrow(this::invalid);
        if (grants.consume(hash, System.currentTimeMillis()) != 1) throw invalid();
        return grant.username;
    }

    private BadCredentialsException invalid() {
        return new BadCredentialsException("Invalid or expired refresh token");
    }

    private String digest(String value) {
        if (value == null || value.length() != 43) throw invalid();
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
