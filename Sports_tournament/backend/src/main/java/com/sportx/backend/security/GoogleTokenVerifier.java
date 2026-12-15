package com.sportx.backend.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.sportx.backend.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class GoogleTokenVerifier {

    private final RestClient.Builder restClientBuilder;

    @Value("${sportx.google.client-id:}")
    private String clientId;

    public VerifiedGoogleUser verify(String idToken) {
        if (clientId == null || clientId.isBlank()) {
            throw new BadRequestException("Google sign-in is not configured on the server");
        }
        if (idToken == null || idToken.isBlank()) {
            throw new BadCredentialsException("Google ID token is required");
        }

        try {
            JsonNode tokenInfo = restClientBuilder.build()
                    .get()
                    .uri("https://oauth2.googleapis.com/tokeninfo?id_token={idToken}", idToken)
                    .retrieve()
                    .body(JsonNode.class);

            if (tokenInfo == null
                    || !clientId.equals(tokenInfo.path("aud").asText())
                    || !isGoogleIssuer(tokenInfo.path("iss").asText())
                    || !tokenInfo.path("email_verified").asBoolean(false)
                    || tokenInfo.path("email").asText().isBlank()
                    || tokenInfo.path("sub").asText().isBlank()) {
                throw new BadCredentialsException("Google ID token is invalid");
            }

            return new VerifiedGoogleUser(
                    tokenInfo.path("email").asText(),
                    tokenInfo.path("name").asText(""),
                    tokenInfo.path("sub").asText(),
                    tokenInfo.path("picture").asText("")
            );
        } catch (RestClientException ex) {
            throw new BadCredentialsException("Google ID token could not be verified", ex);
        }
    }

    private boolean isGoogleIssuer(String issuer) {
        return "accounts.google.com".equals(issuer) || "https://accounts.google.com".equals(issuer);
    }

    public record VerifiedGoogleUser(String email, String name, String googleId, String avatarUrl) {
    }
}
