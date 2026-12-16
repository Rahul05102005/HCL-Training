# SportX OOP Design Review

## Architectural Overview

SportX separates pure Java 21 domain modeling (`core-java/`) from the Spring Boot REST backend (`backend/`):

- **Encapsulation & Immutability:** `core-java` uses Java 21 `record` types (`StandingRecord`, `PlayerStatRecord`, `TournamentResponse`) and private entity fields with controlled mutators.
- **Abstraction & Polymorphism:**
  - `core-java`: Strategy interfaces (`ScoringRule` -> `FootballScoringRule`, `CricketScoringRule`, `BasketballScoringRule`; `FixtureGenerator` -> `RoundRobinFixtureGenerator`, `KnockoutFixtureGenerator`, `LeagueKnockoutFixtureGenerator`) and sealed match results (`MatchResult` -> `WinResult`, `DrawResult`, `AbandonedResult`).
  - `backend`: `FixtureGenerationService` implements `FixtureFormatStrategy` to select between `ROUND_ROBIN` (polygon rotation with odd-team bye handling), `KNOCKOUT` (single-elimination opening bracket with top-seed byes), and `HYBRID` (balanced group-stage round-robin with odd-team bye handling), enforcing tournament status, minimum team count, and duplicate fixture guards.
- **Dedicated DTO Mappers:** `MatchResponseMapper`, `TournamentResponseMapper`, `TeamResponseMapper`, `StandingResponseMapper`, and `CatalogResponseMapper` keep mapping responsibilities cleanly separated from business services.
- **Single Responsibility & Business Guards:** `MatchService` validates venue conflicts (2h), team rest periods (3h), and referee conflicts (2h), and locks `COMPLETED`/`ABANDONED` matches against additional score events.

## Verification

- `core-java`: `9` unit tests passed (`CoreJavaTest`).
- `backend`: `FixtureGenerationServiceTest` (`4` tests) and `ResponseMapperTest` (`1` test) pass within the `41`-test backend suite.
