# Spring Data JPA in SportX

## Entity model

Entities under `backend/src/main/java/com/sportx/backend/entity` map to the Flyway schema:

- `UserEntity` belongs to a `RoleEntity`.
- `TournamentEntity` references a `SportEntity` and its organizer (`UserEntity`).
- `TeamEntity` belongs to a tournament and may reference a manager.
- `PlayerEntity` belongs to a team.
- `FixtureEntity` belongs to a tournament and references home/away teams, optional venue, and optional referee.
- `MatchEntity` has a unique one-to-one fixture and may reference the winning team.
- `ScoreEventEntity` belongs to a match and references the team and optional player responsible for the event.
- `StandingEntity` belongs to a tournament and team; a unique constraint prevents duplicate team standings for the same tournament.
- `AnnouncementEntity` belongs to a tournament and author.

Relationships are mostly unidirectional, which avoids recursive entity serialization. API responses use DTOs, not entities. List-heavy references are lazy; repository entity graphs load the tournament, team, fixture, and event associations needed for DTO mapping within the read transaction.

## Repositories and transactions

Each repository extends `JpaRepository` for CRUD and uses derived queries or JPQL for real application needs. Examples include searching tournaments, finding approved tournament teams, checking scheduling conflicts, and ordering standings.

Services define transaction boundaries. Registration, team/player creation, fixture generation, score events, and finalization are transactional. Finalization and standings changes occur atomically. Read methods use `@Transactional(readOnly = true)` where appropriate.

## Pagination and sorting

Tournament, team, roster, match, live-match, and score-event search/list queries support Spring Data `Page` and `Pageable`. Page sizes are capped at 100, sort properties are endpoint allowlisted, and responses retain array data with page metadata headers. Team player totals are loaded in one grouped aggregate query per page instead of one count query per row.

## Schema ownership

Flyway owns the application schema through `src/main/resources/db/migration/`. Hibernate uses `ddl-auto: validate`. Tests use an isolated in-memory H2 profile with test-only schema generation; `DatabaseMigrationTest` also runs V1 in H2 MySQL mode and verifies the exact V2 form-data copy SQL. Do not run Hibernate create/drop against the MySQL database or add a second production schema manager. MySQL-only DDL remains to be verified against MySQL 8.
