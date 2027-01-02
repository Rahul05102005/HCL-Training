package com.sportx.backend;

import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.security.GoogleTokenVerifier;
import com.sportx.backend.security.VerifiedIdentity;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GoogleTokenVerifierTest {

    @Test
    void verifiesAudienceIssuerAndVerifiedEmailBeforeReturningIdentity() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(anything()).andRespond(withSuccess("""
                {"aud":"sportx-client","iss":"https://accounts.google.com","email_verified":true,
                 "email":"player@example.com","sub":"google-user-1","name":"Player"}
                """, MediaType.APPLICATION_JSON));
        GoogleTokenVerifier verifier = new GoogleTokenVerifier(builder);
        ReflectionTestUtils.setField(verifier, "clientId", "sportx-client");

        VerifiedIdentity user = verifier.verify("header.payload.signature");

        assertEquals("player@example.com", user.email());
        assertEquals("google-user-1", user.providerId());
        server.verify();
    }

    @Test
    void refusesGoogleSignInWhenClientIdIsNotConfigured() {
        GoogleTokenVerifier verifier = new GoogleTokenVerifier(RestClient.builder());

        assertThrows(BadRequestException.class, () -> verifier.verify("header.payload.signature"));
    }
}
