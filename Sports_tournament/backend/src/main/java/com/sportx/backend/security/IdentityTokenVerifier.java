package com.sportx.backend.security;

/** Application-facing contract for verifying an external identity provider token. */
public interface IdentityTokenVerifier {
    VerifiedIdentity verify(String token);
}
