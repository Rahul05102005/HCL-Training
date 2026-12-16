# SportX DTO Separation, Validation, and Dependency Injection

## Constructor-Based Dependency Injection

All Spring controllers, services, security filters/handlers, and configuration classes use constructor injection via Lombok `@RequiredArgsConstructor` and `private final` fields. No `@Autowired` field injection exists in `backend/src/main/java`.

## Strict DTO Separation

Controllers never accept or return JPA entities directly:
- **Auth:** `LoginRequest`, `RegisterRequest`, `GoogleLoginRequest`, `RefreshTokenRequest`, `AuthResponse`, `UserSummaryDto` (never exposes `passwordHash`).
- **Tournaments:** `TournamentCreateRequest`, `TournamentPatchRequest`, `TournamentResponseDto`, `TournamentPulseDto`.
- **Teams & Players:** `TeamCreateRequest`, `TeamResponseDto`, `PlayerCreateRequest`, `PlayerResponseDto`.
- **Matches & Standings:** `FixtureCreateRequest`, `FixtureResponseDto`, `MatchResponseDto`, `ScoreEventRequest`, `ScoreEventResponseDto`, `FinalizeMatchRequest`, `StandingResponseDto`.

## Request & Service Validation

- Controllers apply `@Valid` on `@RequestBody` DTOs.
- Bean Validation annotations align with MySQL column lengths and `CHECK` constraints (`PlayerCreateRequest.jerseyNumber` uses `@Min(1) @Max(99)`, `RegisterRequest.email` enforces `@Email` and `@Size(max = 100)`, `ScoreEventRequest.eventType` enforces `@NotBlank` and `@Size(max = 50)`).
- Services enforce relational and state rules: tournament date ordering, squad capacity limits, role-based signup allowlist (`ORGANIZER`, `REFEREE`, `PLAYER`), venue/team/referee clash buffers, duplicate fixture generation guard, and locking finalized matches from extra score events.
