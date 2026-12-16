# SportX OOP Design Review

## Architectural Overview

SportX separates pure Java 21 domain modeling (`core-java/`) from the Spring Boot REST backend (`backend/`):

- **Encapsulation & Immutability:** `core-java` uses Java 21 `record` types (`StandingRecord`, `PlayerStatRecord`, `TournamentResponse`) and private entity fields with controlled mutators. Backend entities and DTOs keep persistence models separate from API contracts.
- **Abstraction & Polymorphism:** `core-java` defines strategy interfaces (`ScoringRule` with `FootballScoringRule`, `CricketScoringRule`, `BasketballScoringRule`; `FixtureGenerator` with `RoundRobinFixtureGenerator`, `KnockoutFixtureGenerator`, `LeagueKnockoutFixtureGenerator`) and sealed match results (`MatchResult` -> `WinResult`, `DrawResult`, `AbandonedResult`).
- **Inheritance vs. Composition:** Shared identity fields use `BaseEntity` and `Person` (`Player`, `Referee`, `TeamManager`) in `core-java`. In Spring Boot services, behavior is composed across focused services (`TournamentService`, `FixtureGenerationService`, `TournamentPulseService`, `MatchService`, `MatchResponseMapper`, `TeamService`, `StandingService`, `SportVenueService`, `AuthService`).
- **Single Responsibility & Business Guards:**
  - `MatchResponseMapper` isolates entity-to-DTO conversion from match transaction logic.
  - `FixtureGenerationService` isolates round-robin schedule generation and guards against duplicate fixture generation (`409 Conflict`).
  - `MatchService` validates venue conflicts (2-hour window), team rest periods (3-hour window), and referee conflicts (2-hour window), and blocks score events on `COMPLETED` or `ABANDONED` matches.
  - `TeamRepository` duplicate import cleanup was completed.

## Key Source Files

- `core-java/src/main/java/com/sportx/core/{domain,model,scoring,fixture,service,exceptions}/`
- `backend/src/main/java/com/sportx/backend/service/`
- `backend/src/main/java/com/sportx/backend/controller/`
