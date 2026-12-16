# SportX – Initial Project Quality Audit

**Audit Date:** 2026-12-16  
**Project Root:** `C:\Users\prahu\OneDrive\Desktop\HCL-Training\Sports_tournament`  
**Git Repository Root:** `C:\Users\prahu\OneDrive\Desktop\HCL-Training` (branch: `main`)

This initial audit was written after inspecting the entire SportX codebase (`core-java`, `backend`, `database`, `frontend`, Flyway migrations, configuration, tests, and documentation) before making any remediation edits.

---

## Summary Matrix

| # | Requirement | Initial Status |
|---|---|---|
| 1 | Object-Oriented Programming (OOP) design | PARTIALLY IMPLEMENTED |
| 2 | Properly normalized SQL database (1NF, 2NF, 3NF) | PARTIALLY IMPLEMENTED |
| 3 | Database constraints | PARTIALLY IMPLEMENTED |
| 4 | Database indexes | PARTIALLY IMPLEMENTED |
| 5 | Clean JPA entity relationships | PARTIALLY IMPLEMENTED |
| 6 | Pagination, sorting, and filtering | PARTIALLY IMPLEMENTED |
| 7 | Constructor-based dependency injection | IMPLEMENTED |
| 8 | Strict DTO separation | IMPLEMENTED |
| 9 | Request validation | PARTIALLY IMPLEMENTED |
| 10 | Global exception handling (`@RestControllerAdvice`) | PARTIALLY IMPLEMENTED |
| 11 | Correct HTTP status codes | PARTIALLY IMPLEMENTED |
| 12 | Complete Swagger / OpenAPI documentation | PARTIALLY IMPLEMENTED |
| 13 | Clean GitHub branch and repository structure | PARTIALLY IMPLEMENTED |
| 14 | Working MySQL 8 database | PARTIALLY IMPLEMENTED |
| 15 | Fully integrated React frontend & Spring Boot backend | PARTIALLY IMPLEMENTED |

---

## Detailed Requirement Audit

### 1. Object-Oriented Programming (OOP) Design
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `core-java` implements inheritance (`BaseEntity`, `Person` -> `Player`, `Referee`, `TeamManager`), sealed match result hierarchies (`MatchResult` -> `WinResult`, `DrawResult`, `AbandonedResult`), Java 21 records (`StandingRecord`, `PlayerStatRecord`, `TournamentResponse`), strategy interfaces (`ScoringRule`, `FixtureGenerator`), and `SchedulingService`.
  - `backend` separates controllers, services, repositories, entities, DTOs, security, and exception advice, and already extracts `MatchResponseMapper`, `FixtureGenerationService`, and `TournamentPulseService`.
- **Relevant Source File Paths:**
  - `core-java/src/main/java/com/sportx/core/{domain,model,scoring,fixture,service,exceptions}/`
  - `backend/src/main/java/com/sportx/backend/service/{TournamentService,FixtureGenerationService,TournamentPulseService,MatchService,MatchResponseMapper,TeamService,StandingService,SportVenueService,AuthService}.java`
- **Identified Gaps:**
  - `MatchService.addScoreEvent` does not prevent recording score events on already `COMPLETED` or `ABANDONED` matches.
  - `MatchService.createFixture` checks venue and team schedule conflicts, but does not check referee double-booking conflicts even though `refereeId` is supported.
  - `FixtureGenerationService.generate` does not guard against duplicate round-robin generation if fixtures already exist for a tournament.
  - `TeamRepository.java` contains a duplicate `import org.springframework.data.repository.query.Param;`.
- **Required Improvements:**
  - Add match-state guard in `MatchService.addScoreEvent`, referee conflict check in `MatchService.createFixture`, duplicate-fixture guard in `FixtureGenerationService.generate`, and remove the duplicate import in `TeamRepository.java`.
- **Testing Needed:**
  - Service unit/integration tests for referee conflict detection, completed-match score protection, and duplicate fixture generation protection; keep existing 9 `core-java` tests passing.

---

### 2. Properly Normalized SQL Database (1NF, 2NF, 3NF)
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - Flyway migrations `V1__create_sportx_schema.sql`, `V2__normalize_standings_and_query_indexes.sql`, and `V3__align_standing_form_result_column.sql` define 13 tables (`roles`, `users`, `sports`, `venues`, `tournaments`, `teams`, `players`, `fixtures`, `matches`, `score_events`, `standings`, `standing_form_results`, `announcements`).
  - `V2` moved repeating form-guide characters into `standing_form_results` (1NF) and dropped score-derived columns (`matches.winner_team_id`, `matches.is_draw`, `standings.goal_difference`) (3NF).
- **Relevant Source File Paths:**
  - `backend/src/main/resources/db/migration/V1__create_sportx_schema.sql`
  - `backend/src/main/resources/db/migration/V2__normalize_standings_and_query_indexes.sql`
  - `backend/src/main/resources/db/migration/V3__align_standing_form_result_column.sql`
  - `database/README.md`
- **Identified Gaps:**
  - Previous audit notes indicated live MySQL 8 verification against `sportx_db` had not yet been confirmed directly in `information_schema` / `flyway_schema_history`.
  - `database/README.md` only mentions V1/V2 examples and does not note V3.
- **Required Improvements:**
  - Inspect live `sportx_db` on MySQL 8 directly (`SHOW TABLES`, `flyway_schema_history`, table definitions) to verify all migrations and 3NF table structure are active on MySQL 8. Update `database/README.md` if needed.
- **Testing Needed:**
  - Live MySQL 8 inspection of `sportx_db` tables and `flyway_schema_history`, plus existing `DatabaseMigrationTest`.

---

### 3. Database Constraints
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `V1` and `V2` define `PRIMARY KEY`, `FOREIGN KEY` (`ON DELETE RESTRICT` / `CASCADE` / `SET NULL`), `UNIQUE` constraints (`uq_roles_name`, `uq_users_username`, `uq_users_email`, `uq_sports_name`, `uq_teams_tournament_name`, `uq_teams_tournament_short_name`, `uq_players_team_jersey`, `uq_matches_fixture`, `uq_standings_tournament_team`, `uq_standing_form_sequence`), `CHECK` constraints, and `DEFAULT` values.
- **Relevant Source File Paths:**
  - `backend/src/main/resources/db/migration/V1__create_sportx_schema.sql`
  - `backend/src/main/resources/db/migration/V2__normalize_standings_and_query_indexes.sql`
- **Identified Gaps:**
  - Live MySQL 8 verification of all active `CHECK`, `UNIQUE`, and `FOREIGN KEY` constraints in `sportx_db` has not been recorded yet.
- **Required Improvements:**
  - Query `information_schema.TABLE_CONSTRAINTS` and `information_schema.REFERENTIAL_CONSTRAINTS` on live MySQL 8 `sportx_db` to confirm every constraint is enforced.
- **Testing Needed:**
  - Live MySQL constraint query verification and negative API tests that confirm duplicate/conflict cases return `409 Conflict` without leaking DB internals.

---

### 4. Database Indexes
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `V1` and `V2` create indexes aligned to repository queries (`idx_teams_tournament_registration`, `idx_teams_tournament_created`, `idx_fixtures_tournament_scheduled`, `idx_fixtures_venue_scheduled`, `idx_fixtures_home_scheduled`, `idx_fixtures_away_scheduled`, `idx_matches_status`, `idx_announcements_tournament_created`, `idx_score_events_match`, `idx_standings_tournament_rank`, `idx_tournaments_status_start_date`) and drop redundant `idx_players_team`.
- **Relevant Source File Paths:**
  - `backend/src/main/resources/db/migration/V1__create_sportx_schema.sql`
  - `backend/src/main/resources/db/migration/V2__normalize_standings_and_query_indexes.sql`
  - `backend/src/main/java/com/sportx/backend/repository/*.java`
- **Identified Gaps:**
  - Live MySQL 8 `information_schema.STATISTICS` / `SHOW INDEX` verification has not been recorded for `sportx_db`.
- **Required Improvements:**
  - Verify all expected indexes on live MySQL 8 `sportx_db` and confirm there are no duplicate or missing query indexes.
- **Testing Needed:**
  - Live MySQL index inspection and `EXPLAIN` verification on key queries if appropriate.

---

### 5. Clean JPA Entity Relationships
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - Entities use `@ManyToOne(fetch = FetchType.LAZY)`, `@OneToOne(fetch = FetchType.LAZY)`, and `@OneToMany(mappedBy = "standing", cascade = CascadeType.ALL, orphanRemoval = true)`.
  - Repositories use `@EntityGraph` and grouped count projections (`countTeamsByTournamentIds`, `countPlayersByTeamIds`) to avoid N+1 queries.
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/entity/*.java`
  - `backend/src/main/java/com/sportx/backend/repository/*.java`
- **Identified Gaps:**
  - `UserEntity.role` is configured with `FetchType.EAGER` (`@ManyToOne(fetch = FetchType.EAGER)`), whereas `UserRepository.findByUsername` and `findByEmail` do not use `@EntityGraph(attributePaths = "role")`.
- **Required Improvements:**
  - Change `UserEntity.role` to `FetchType.LAZY` and add `@EntityGraph(attributePaths = "role")` on `UserRepository.findByUsername`, `findByEmail`, and `findById` (or keep auth lookups transactional with entity graph) so lazy loading never triggers unexpected N+1 or `LazyInitializationException`.
- **Testing Needed:**
  - Auth login, JWT filter loading, and JPA relationship tests verifying `UserPrincipal` loads roles cleanly with `FetchType.LAZY`.

---

### 6. Pagination, Sorting, and Filtering
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `PaginationSupport` implements bounded `PageRequest` (`size` 1–100), allowlisted sort fields, and `X-Total-Count`, `X-Total-Elements`, `X-Page`, `X-Page-Size`, `X-Total-Pages`, `X-Has-Next`, `X-Has-Previous` headers.
  - Endpoints supporting pagination: `GET /api/v1/tournaments` (opt-in), `GET /api/v1/tournaments/{id}/teams`, `GET /api/v1/teams/{id}/players`, `GET /api/v1/tournaments/{id}/matches`, `GET /api/v1/matches/live`, `GET /api/v1/matches/{id}/score-events`.
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/util/PaginationSupport.java`
  - `backend/src/main/java/com/sportx/backend/controller/{Tournament,Team,Match}Controller.java`
  - `frontend/src/pages/{MatchesPage,TeamsPage}.tsx`
  - `frontend/src/components/PaginationControls.tsx`
- **Identified Gaps:**
  - `GET /api/v1/tournaments/{tournamentId}/matches` has no server-side `status` filter parameter, so `MatchesPage.tsx` filters only the 10 items on the current page instead of querying filtered matches from the backend.
  - `GET /api/v1/tournaments/{tournamentId}/teams` has no optional `search` or `registrationStatus` filter parameter.
  - `MatchesPage.tsx` does not reset `matchPage` to `0` when changing `statusFilter` or `currentTournament`.
- **Required Improvements:**
  - Add optional `status` filter to `GET /api/v1/tournaments/{tournamentId}/matches` and optional `search` filter to `GET /api/v1/tournaments/{tournamentId}/teams`; update `matchSlice.ts` and `MatchesPage.tsx` to pass `status` and reset page on filter/tournament change.
- **Testing Needed:**
  - MockMvc tests for match status filtering + pagination + sorting + invalid sort/page-size (`400`), and frontend build verification.

---

### 7. Constructor-Based Dependency Injection
- **Status:** `IMPLEMENTED`
- **Current Implementation:**
  - All controllers, services, security components, and config classes use Lombok `@RequiredArgsConstructor` with `private final` fields (zero `@Autowired` field injections in `backend/src/main/java`).
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/{controller,service,security,config}/*.java`
- **Identified Gaps:**
  - None in main source code.
- **Required Improvements:**
  - Preserve constructor injection in any new or modified classes.
- **Testing Needed:**
  - Existing Spring context boot and integration tests (`SportXBackendApplicationTests` and full suite).

---

### 8. Strict DTO Separation
- **Status:** `IMPLEMENTED`
- **Current Implementation:**
  - Every controller accepts Request DTOs (`LoginRequest`, `RegisterRequest`, `TournamentCreateRequest`, `TournamentPatchRequest`, `TeamCreateRequest`, `PlayerCreateRequest`, `FixtureCreateRequest`, `ScoreEventRequest`, `FinalizeMatchRequest`) and returns Response DTOs wrapped in `ApiResponse<T>`. Sensitive fields such as `UserEntity.password` are never exposed.
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/dto/**/*.java`
  - `backend/src/main/java/com/sportx/backend/controller/*.java`
- **Identified Gaps:**
  - No direct entity exposure found; keep DTO boundaries intact when adding filters or endpoints.
- **Required Improvements:**
  - Maintain strict DTO separation in all edits and document DTO schemas in OpenAPI.
- **Testing Needed:**
  - Verify JSON payloads in controller tests do not contain entity-only fields such as `passwordHash` or lazy Hibernate proxies.

---

### 9. Request Validation
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - Controllers use `@Valid` on `@RequestBody` DTOs with Jakarta annotations (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Min`, `@Max`, `@Positive`, `@PositiveOrZero`, `@FutureOrPresent`, `@AssertTrue`).
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/dto/**/*.java`
  - `backend/src/main/java/com/sportx/backend/service/*.java`
- **Identified Gaps:**
  - `PlayerCreateRequest.jerseyNumber` uses `@PositiveOrZero`, allowing `0` or `> 99`, whereas MySQL `V1` enforces `CHECK (jersey_number IS NULL OR jersey_number BETWEEN 1 AND 99)`. `PlayerCreateRequest.fullName` also lacks `@Size(max = 120)`.
  - `RegisterRequest.email` lacks `@Size(max = 100)` (column length in `V1` is `VARCHAR(100)`).
  - `ScoreEventRequest.eventType` lacks `@Size(max = 50)`.
  - Missing automated tests explicitly asserting `400 Bad Request` validation field details on invalid tournament/team/player/score DTOs.
- **Required Improvements:**
  - Align `PlayerCreateRequest`, `RegisterRequest`, and `ScoreEventRequest` Bean Validation annotations with the MySQL schema bounds, and add service-level state checks.
- **Testing Needed:**
  - MockMvc tests verifying invalid DTO payloads return `400` with field-level `details` in `ProblemDetail`.

---

### 10. Global Exception Handling (`@RestControllerAdvice`)
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `GlobalExceptionHandler` handles domain exceptions (`ResourceNotFoundException`, `BadRequestException`, `ConflictException`, `FixtureConflictException`), Spring Security (`BadCredentialsException`, `AccessDeniedException`), validation/binding (`MethodArgumentNotValidException`, `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `ConstraintViolationException`), `DataIntegrityViolationException`, HTTP method/media negotiation, and unexpected `Exception` using RFC 9457 `ProblemDetail` (`application/problem+json`).
  - `ApiSecurityErrorHandler` handles filter-chain 401/403 responses with consistent `ProblemDetail` JSON.
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/exception/GlobalExceptionHandler.java`
  - `backend/src/main/java/com/sportx/backend/security/ApiSecurityErrorHandler.java`
- **Identified Gaps:**
  - Need automated tests covering `403 Forbidden`, `404 Not Found`, validation `400` `details`, and conflict `409` responses from `GlobalExceptionHandler`.
- **Required Improvements:**
  - Keep `GlobalExceptionHandler` clean and add test coverage for all error categories.
- **Testing Needed:**
  - MockMvc tests for 400 validation details, 401, 403, 404, and 409 `application/problem+json` responses.

---

### 11. Correct HTTP Status Codes
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `POST` resource creations return `201 Created`; `GET`, `PUT`, `PATCH`, and action commands return `200 OK`; `DELETE /api/v1/tournaments/{id}` returns `204 No Content`; errors map to `400`, `401`, `403`, `404`, `406`, `409`, `500`.
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/controller/*.java`
  - `backend/src/main/java/com/sportx/backend/exception/GlobalExceptionHandler.java`
- **Identified Gaps:**
  - Existing tests verify `200`, `201` (register), `400`, `401`, `406`, `409`, but lack tests for `201` on team/player/fixture/score-event creation, `204` on successful empty tournament deletion, `403` on unauthorized role/non-owner calls, and `404` on missing resources.
- **Required Improvements:**
  - Add MockMvc tests covering `201`, `204`, `403`, and `404` across endpoints.
- **Testing Needed:**
  - End-to-end MockMvc assertions for every status code listed above.

---

### 12. Complete Swagger / OpenAPI Documentation
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `springdoc-openapi-starter-webmvc-ui:2.5.0` is configured in `pom.xml` and `OpenApiConfig.java` with API metadata, JWT bearer scheme, `ProblemDetail` schema, global error response mapping, and pagination header documentation.
- **Relevant Source File Paths:**
  - `backend/src/main/java/com/sportx/backend/config/OpenApiConfig.java`
  - `backend/src/main/java/com/sportx/backend/controller/*.java`
  - `backend/src/main/java/com/sportx/backend/dto/**/*.java`
- **Identified Gaps:**
  - Most request and response DTOs lack `@Schema` descriptions/examples (only `TournamentPatchRequest` currently uses `@Schema`).
  - `OpenApiConfig` infers some statuses by method name rather than explicit `@ApiResponses` or parameter documentation where helpful.
- **Required Improvements:**
  - Add concise `@Schema` descriptions and realistic examples to request and response DTOs, and verify Swagger UI / `/v3/api-docs` live and in tests.
- **Testing Needed:**
  - Test `/v3/api-docs` includes DTO schemas, JWT security requirement, error responses, and pagination parameters/headers; verify live `http://localhost:8080/v3/api-docs` and `/swagger-ui.html`.

---

### 13. Clean GitHub Branch and Repository Structure
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - Repository root is `C:\Users\prahu\OneDrive\Desktop\HCL-Training`, on `main` aligned with `origin/main`.
  - `.gitignore` excludes `.env`, `node_modules/`, `target/`, `dist/`, and logs.
- **Relevant Source File Paths:**
  - `.gitignore` (repository root)
  - `Sports_tournament/README.md`
  - `Sports_tournament/docs/project-quality-audit/` (not yet created)
- **Identified Gaps:**
  - Root `.gitignore` currently ignores bare `backend/` and `database/` directories (lines 98 and 100), which causes any newly created files in `Sports_tournament/backend/` or `Sports_tournament/database/` to be hidden from `git status`.
  - `Sports_tournament/README.md` has file links pointing to `Sports%20tournament` instead of `Sports_tournament` and inaccurately describes `frontend/src/api/client.ts` as an "Axios client" even though it uses the browser `fetch` API.
  - `Sports_tournament/docs/project-quality-audit/` does not exist yet (existing docs live in `docs/spring-boot-rest-api/`).
  - Working tree contains unrelated training modifications/untracked files outside `Sports_tournament/` that must not be staged or deleted.
- **Required Improvements:**
  - Fix root `.gitignore` so `Sports_tournament/backend/` and `Sports_tournament/database/` are not ignored (while still ignoring `target/`, `.m2/`, `.env`, `node_modules/`, `dist/`).
  - Fix `Sports_tournament/README.md` links and Fetch API description.
  - Create all 11 required audit documents under `Sports_tournament/docs/project-quality-audit/`.
  - Inspect local/remote branches and document branch status cleanly without deleting unique/training branches.
- **Testing Needed:**
  - Verify `git status` shows all intended `Sports_tournament` files (including new backend tests) without exposing secrets or `.env`.

---

### 14. Working MySQL 8 Database
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - `application.yml` configures MySQL 8 (`jdbc:mysql://localhost:3306/sportx_db`, Flyway enabled, `clean-disabled: true`, `baseline-on-migrate: false`, `ddl-auto: validate`).
  - `MySQL80` Windows service is installed and running; `%LOCALAPPDATA%\SportX\sportx.env` exists locally.
- **Relevant Source File Paths:**
  - `backend/src/main/resources/application.yml`
  - `backend/src/main/resources/application-dev.yml`
  - `Sports_tournament/.env.example`
  - `Sports_tournament/start-sportx.ps1`
  - `Sports_tournament/start-sportx.bat`
  - `Sports_tournament/START_SPORTX.md`
- **Identified Gaps:**
  - Need direct live verification of `sportx_db` schema, Flyway `flyway_schema_history` (V1, V2, V3), constraints, indexes, and seeded row counts using `mysql.exe`.
  - `start-sportx.ps1` launches `mvn spring-boot:run` without `-s .m2/settings-sportx.xml`, which can fail on machines where dependencies are cached in `backend/.m2/repository` rather than `%USERPROFILE%\.m2`.
- **Required Improvements:**
  - Inspect live `sportx_db` with `mysql.exe` (without exposing passwords or resetting data), and enhance `start-sportx.ps1` to pass `-s .m2/settings-sportx.xml` when present.
- **Testing Needed:**
  - Direct MySQL 8 queries verifying `SHOW TABLES`, `flyway_schema_history`, constraints, indexes, foreign keys, and live row counts.

---

### 15. Fully Integrated React Frontend & Spring Boot Backend
- **Status:** `PARTIALLY IMPLEMENTED`
- **Current Implementation:**
  - React 18 + TypeScript + Vite + Redux Toolkit SPA (`frontend/src`) communicates with Spring Boot `/api/v1` via Vite proxy using native `fetch` in `frontend/src/api/client.ts` (including automatic JWT refresh retry).
  - Role-specific dashboards (`AdminDashboard`, `OrganizerDashboard`, `RefereeDashboard`, `PlayerDashboard`, `SpectatorDashboard`), `MatchesPage`, `StandingsPage`, `TeamsPage`, `LoginPage`, `RegisterPage` are implemented.
- **Relevant Source File Paths:**
  - `frontend/src/api/client.ts`
  - `frontend/src/store/*.ts`
  - `frontend/src/pages/*.tsx`
  - `frontend/src/components/**/*.tsx`
  - `frontend/vite.config.ts`
- **Identified Gaps:**
  - `MatchesPage.tsx` performs status filtering (`ALL`, `LIVE`, `SCHEDULED`, `COMPLETED`) only on the 10 items already fetched for the current page, rather than querying the backend with a `status` filter.
  - Live end-to-end integration test after latest backend/frontend edits is still needed.
- **Required Improvements:**
  - Wire server-side match status filtering into `MatchController`, `MatchService`, `MatchRepository`, `matchSlice.ts`, and `MatchesPage.tsx`.
  - Rebuild frontend (`npm run build`), restart backend cleanly if backend code changes, and verify live frontend -> backend -> MySQL endpoints end-to-end.
- **Testing Needed:**
  - `npm run build` (`tsc && vite build`), backend `mvn test`, and live HTTP integration checks across auth, tournaments, teams, players, matches, standings, pagination, filtering, and Swagger UI.
