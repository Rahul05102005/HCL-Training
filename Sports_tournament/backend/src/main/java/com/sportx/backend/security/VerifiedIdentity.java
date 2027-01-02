package com.sportx.backend.security;

/** Provider-neutral identity claims accepted by the authentication application service. */
public record VerifiedIdentity(String email, String name, String providerId, String avatarUrl) {
}
