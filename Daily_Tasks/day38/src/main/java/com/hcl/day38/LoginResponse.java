package com.hcl.day38;

public record LoginResponse(String accessToken, String refreshToken, long expiresIn) {}
