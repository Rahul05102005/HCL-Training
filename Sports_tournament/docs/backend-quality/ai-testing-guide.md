# SportX – Responsible AI-Assisted Test Generation Guide

This guide explains how developers can use **GitHub Copilot** (or similar AI coding assistants) to accelerate JUnit 5 and Mockito test creation for **SportX** **without** blindly accepting broken mocks or weak assertions.

*(Note: SportX does not integrate external AI APIs into its runtime backend; this guide documents responsible developer workflow for testing.)*

---

## 1. Useful Prompt Patterns for SportX

### Prompt 1 – Service Unit Test with Mockito (`StandingService`)
> *"Write a JUnit 5 and Mockito unit test class `StandingServiceTest` for `com.sportx.backend.service.StandingService`. Instantiate `StandingService` using its constructor with a `@Mock StandingRepository` and a real `StandingResponseMapper`. Cover home win (+3 pts, 'W'/'L'), away win (+3 pts, 'L'/'W'), draw (+1 pt each, 'D'/'D'), and sequential rank assignment in `getStandingsByTournament`."*

### Prompt 2 – Validation & Conflict Boundary Test (`TeamService`)
> *"Generate JUnit 5 unit tests for `TeamService` verifying: (1) auto-generation of a 3-letter uppercase `shortName` when omitted, (2) `BadRequestException` when `countByTournamentId` meets `maxTeams`, (3) `BadRequestException` when `addPlayerToTeam` hits `sport.getMaxSquadSize()`, and (4) `ResourceNotFoundException` for a missing team ID."*

### Prompt 3 – Security & Role Authorization Integration Test (`MatchLifecycleIntegrationTest`)
> *"Write a `@SpringBootTest` + `@AutoConfigureMockMvc` test using `@ActiveProfiles("test")` and `@Transactional` that logs in via `POST /api/v1/auth/login`, verifies `GET /api/v1/auth/me` with Bearer token returns 200 and invalid token returns 401, and tests `POST /api/v1/matches/{id}/score-events` authorization (401 unauthenticated, 403 for `player1`, 201 for `referee1`)."*

---

## 2. How to Review AI-Generated Tests & Mockito Mocks

Never accept an AI-generated test just because it compiles. Verify these 5 checkpoints:

1. **Does it match real constructor & method signatures?**
   - Example: AI frequently guesses constructor parameter order. In SportX, `UserPrincipal` takes `(id, username, email, password, authorities, active)` — always verify against the real class (`UserPrincipal.java`, `GoogleLoginRequest.java`, `VerifiedGoogleUser`).
2. **Are mocks stubbing only real collaborators?**
   - Prefer passing real lightweight mappers (`new StandingResponseMapper()`, `new TeamResponseMapper()`) rather than mocking DTO mappers, so mapping logic is verified too.
3. **Check for unnecessary or unused stubbing:**
   - Mockito's strict mode (`@ExtendWith(MockitoExtension.class)`) flags unused `when(...)` stubs with `UnnecessaryStubbingException`. Never add `@MockitoSettings(strictness = Strictness.LENIENT)` to hide dead stubs — delete unused stubs instead.
4. **Watch out for weak assertions:**
   - **Bad (weak):** `assertNotNull(result);` or `verify(repo).save(any());` alone — a broken calculation would still pass!
   - **Good (strong):** Assert exact business values, e.g., `assertEquals(3, home.getPoints()); assertEquals("W", home.getRecentFormGuide()); assertThrows(BadRequestException.class, ...);`.
5. **Ensure tests actually express business requirements:**
   - Confirm edge cases come from SportX rules (e.g., venue 2-hour clash buffer, team 3-hour rest buffer, non-admin registration restriction, odd-team bye rotation, duplicate jersey `409 Conflict`).

---

## 3. Common Mistakes in AI-Generated Tests (And How SportX Avoids Them)

| Common AI Mistake | Why It Is Dangerous | Correct Approach Used in SportX |
|---|---|---|
| Stubbing `when(repo.save(any())).thenReturn(new Entity())` without assigning IDs | Causes `NullPointerException` or skips inspecting modified state | Use `thenAnswer(inv -> { var e = inv.getArgument(0); e.setId(1L); return e; })` |
| Catching exceptions and calling `assertTrue(true)` | Hides failing validation rules | Use `assertThrows(BadRequestException.class, () -> ...)` or MockMvc `status().isBadRequest()` |
| Pointing integration tests at production/dev MySQL | Corrupts or deletes real user data | Isolate tests with `@ActiveProfiles("test")` (`application-test.yml`) or ephemeral `@Testcontainers` |
| Mocking `SecurityEvaluator` or disabling filters | Misses real `401` / `403` security regressions | Test real JWT filters and `@PreAuthorize` via `MockMvc` + `@WithUserDetails` |
| Testing getters/setters only to inflate JaCoCo % | High coverage number with zero bug detection | Test branching business rules (`FixtureGenerationServiceTest`, `StandingServiceTest`, `AuthServiceTest`) |
