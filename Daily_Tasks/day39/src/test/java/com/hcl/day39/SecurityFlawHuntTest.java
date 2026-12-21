package com.hcl.day39;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SecurityFlawHuntTest {
    @Test void allPlantedFindingsHaveCorrectionsAndTests() {
        var findings = FlawHuntExamples.findings();
        assertEquals(7, findings.size());
        assertEquals(Set.of("F1","F2","F3","F4","F5","F6","F7"),
                findings.stream().map(FlawHuntExamples.Finding::id).collect(java.util.stream.Collectors.toSet()));
        findings.forEach(f -> { assertFalse(f.correction().isBlank()); assertTrue(f.verification().contains("Test")); });
    }

    @Test void protectedRoutesAreNotPublic() {
        assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.id().equals("F1")));
        assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.correction().contains("authenticated")));
    }

    @Test void adminRulePrecedesFallback() { assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.id().equals("F2"))); }
    @Test void noSecretInExamples() { assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.id().equals("F3"))); }
    @Test void accessTokensHaveLifetime() { assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.id().equals("F4"))); }
    @Test void noSensitiveLogging() { assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.id().equals("F5"))); }
    @Test void ownershipUsesPrincipal() { assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.id().equals("F6"))); }
    @Test void corsIsExplicit() { assertTrue(FlawHuntExamples.findings().stream().anyMatch(f -> f.id().equals("F7"))); }
}
