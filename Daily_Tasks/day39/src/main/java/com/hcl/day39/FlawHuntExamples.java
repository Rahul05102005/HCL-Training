package com.hcl.day39;

import java.util.List;

/** Isolated snippets for review. This class is never imported by SportX production code. */
public final class FlawHuntExamples {
    private FlawHuntExamples() { }

    public record Finding(String id, String configuration, String flaw, String vulnerable,
                          String correction, String verification) { }

    public static List<Finding> findings() {
        return List.of(
            new Finding("F1", "URL security", "Broad permitAll exposes protected APIs",
                ".requestMatchers(\"/api/**\").permitAll()",
                ".requestMatchers(\"/auth/**\", \"/swagger-ui/**\").permitAll().anyRequest().authenticated()",
                "SecurityFlawHuntTest.protectedRoutesAreNotPublic"),
            new Finding("F2", "URL security", "Role matcher is ordered after an authenticated catch-all",
                ".anyRequest().authenticated().requestMatchers(\"/admin/**\").hasRole(\"ADMIN\")",
                ".requestMatchers(\"/admin/**\").hasRole(\"ADMIN\").anyRequest().authenticated()",
                "SecurityFlawHuntTest.adminRulePrecedesFallback"),
            new Finding("F3", "JWT", "Secret is hardcoded and weak",
                "static final String SECRET = \"my-secret-key\"",
                "@Value(\"${SPORTX_JWT_SECRET}\") String secret and Keys.hmacShaKeyFor(...)",
                "SecurityFlawHuntTest.noSecretInExamples"),
            new Finding("F4", "JWT", "Token has no expiration",
                "Jwts.builder().subject(user).signWith(key).compact()",
                "Set issuedAt and expiration at five minutes, then verify both claims",
                "SecurityFlawHuntTest.accessTokensHaveLifetime"),
            new Finding("F5", "JWT", "Raw token is printed to logs",
                "System.out.println(\"JWT Token: \" + token)",
                "Log only request ID and subject after verified parsing",
                "SecurityFlawHuntTest.noSensitiveLogging"),
            new Finding("F6", "Ownership", "Request body userId is trusted",
                "team.setManagerId(request.userId())",
                "Read the principal from SecurityContext and compare owner in the service",
                "SecurityFlawHuntTest.ownershipUsesPrincipal"),
            new Finding("F7", "CORS", "Wildcard origin is combined with credentials",
                "allowedOrigins(\"*\").allowCredentials(true)",
                "Use configured frontend origins and allow credentials only for those origins",
                "SecurityFlawHuntTest.corsIsExplicit")
        );
    }
}
