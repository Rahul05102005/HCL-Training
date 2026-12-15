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

Relationships are mostly unidirectional, which avoids recursive entity serialization. API responses use DTOs, not entities. Several child links are lazy; some fixture/team and catalog references are eager for current mapping flows. Watch these eager associations as records grow.

## Repositories and transactions

Each repository extends `JpaRepository` for CRUD and uses derived queries or JPQL for real application needs. Examples include searching tournaments, finding approved tournament teams, checking scheduling conflicts, and ordering standings.

Services define transaction boundaries. Registration, team/player creation, fixture generation, score events, and finalization are transactional. Finalization and standings changes occur atomically. Read methods use `@Transactional(readOnly = true)` where appropriate.

## Pagination and sorting

Tournament search/status/list queries support Spring Data `Page` and `Pageable`, sorted by start date. The HTTP list endpoint opts into this behavior with `page` and `size`, capped at 100 rows. It returns the legacy list in `data` plus page metadata headers. Omitting pagination parameters preserves existing clients. Other collection endpoints are not paginated yet and should receive the same compatibility design before high-volume use.

## Schema ownership

Flyway owns the application schema through `src/main/resources/db/migration/V1__create_sportx_schema.sql`. Hibernate uses `ddl-auto: validate`. Tests use an isolated in-memory H2 profile with Flyway disabled and test-only schema generation. Do not run Hibernate create/drop against the MySQL database or add a second production schema manager.
