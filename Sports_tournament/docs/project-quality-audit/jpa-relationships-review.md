# SportX JPA Relationships Review

## Relationship Mapping & Fetch Strategies

All JPA entities in `backend/src/main/java/com/sportx/backend/entity/` use clean unidirectional or focused associations without infinite JSON serialization loops (controllers return DTOs only):

- **`UserEntity` -> `RoleEntity` (`@ManyToOne`):** Updated from `FetchType.EAGER` to `FetchType.LAZY`, paired with `@EntityGraph(attributePaths = "role")` on `UserRepository.findById`, `findByUsername`, and `findByEmail`.
- **`TournamentEntity` -> `SportEntity`, `UserEntity` (`@ManyToOne(fetch = FetchType.LAZY)`):** Loaded with `@EntityGraph(attributePaths = {"sport", "organizer"})` on repository list/search queries.
- **`TeamEntity` -> `TournamentEntity`, `UserEntity` (`@ManyToOne(fetch = FetchType.LAZY)`):** Loaded with `@EntityGraph(attributePaths = {"tournament", "tournament.sport", "manager"})`. Player counts for paged team lists use a grouped projection (`TeamRepository` / `PlayerRepository.countPlayersByTeamIds`) to avoid N+1 count queries.
- **`PlayerEntity` -> `TeamEntity` (`@ManyToOne(fetch = FetchType.LAZY)`):** Loaded with `@EntityGraph(attributePaths = "team")`.
- **`FixtureEntity` -> `TournamentEntity`, `TeamEntity` (home/away), `VenueEntity`, `UserEntity` (referee):** All `@ManyToOne(fetch = FetchType.LAZY)`.
- **`MatchEntity` -> `FixtureEntity` (`@OneToOne(fetch = FetchType.LAZY)`):** Unique `fixture_id` enforces 1:1 relationship; `MatchRepository` uses `@EntityGraph` across `fixture`, `tournament`, `homeTeam`, `awayTeam`, `venue`, and `referee`.
- **`ScoreEventEntity` -> `MatchEntity`, `TeamEntity`, `PlayerEntity` (`@ManyToOne(fetch = FetchType.LAZY)`):** Loaded with `@EntityGraph(attributePaths = {"team", "player"})`.
- **`StandingEntity` -> `StandingFormResultEntity` (`@OneToMany(mappedBy = "standing", cascade = CascadeType.ALL, orphanRemoval = true)`):** Lazy by default; `StandingRepository.findRankedStandingsByTournamentId` fetches `team` and `formResults` via `@EntityGraph`.
- **`AnnouncementEntity` -> `TournamentEntity`, `UserEntity` (`@ManyToOne(fetch = FetchType.LAZY)`):** Bounded top-4 fetch for `TournamentPulseService`.
