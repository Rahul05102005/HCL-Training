# SportX – Backend Code Quality, JaCoCo & SonarQube Guide

This guide explains how **SportX** applies Java & Spring Boot coding standards, clean code practices, **JaCoCo** coverage reporting, and **SonarQube** static analysis.

---

## 1. Clean Code & Separation of Concerns

SportX strictly follows layered Spring Boot responsibilities:

1. **Controllers (`com.sportx.backend.controller.*`):**
   - Handle HTTP routes, `@Valid` request payloads, `@PreAuthorize` checks, response status codes (`200`, `201`, `204`), and Swagger annotations.
   - Never execute SQL or return JPA entities directly.
2. **Services & Mappers (`com.sportx.backend.service.*`):**
   - Hold business rules, clash checks, and `@Transactional` boundaries (`TournamentService`, `TeamService`, `MatchService`, `StandingService`, `AuthService`, `FixtureGenerationService`).
   - Dedicated response mappers (`TournamentResponseMapper`, `TeamResponseMapper`, `StandingResponseMapper`, `CatalogResponseMapper`, `MatchResponseMapper`) convert JPA entities into DTOs.
3. **Repositories (`com.sportx.backend.repository.*`):**
   - Handle database access via Spring Data JPA, JPQL projections, `@EntityGraph`, and pessimistic/optimistic locks.
4. **Exception Handling & Validation (`exception/*`, `security/ApiSecurityErrorHandler.java`, `validation/*`):**
   - Centralized RFC 9457 `ProblemDetail` responses in `GlobalExceptionHandler`; security filter `401`/`403` errors handled consistently in `ApiSecurityErrorHandler`.

---

## 2. Java Coding Standards & Defensive Coding

- **Naming Conventions:**
  - `PascalCase` for classes, interfaces, records, and enums (`TournamentController`, `TournamentResponseMapper`).
  - `camelCase` for methods and fields (`createFixture`, `maxSquadSize`).
  - `UPPER_SNAKE_CASE` for constants (`TEAM_REST_BUFFER_HOURS`, `DEFAULT_MIN_TEAMS`).
- **Constructor Injection:**
  - All Spring components inject `private final` dependencies via constructors (`@RequiredArgsConstructor`), with **zero `@Autowired` field injections**.
- **Avoiding Magic Values & Long Methods:**
  - Buffer hours (`VENUE_CONFLICT_BUFFER_HOURS = 2`, `TEAM_REST_BUFFER_HOURS = 3`), role sets (`SELF_REGISTRATION_ROLES`), and defaults (`DEFAULT_MIN_TEAMS = 4`, `DEFAULT_MAX_TEAMS = 16`) are declared as named constants.
  - Complex workflows like `MatchService.createFixture` delegate validation and conflict resolution into focused private helpers (`validateFixtureTeamsAndDates`, `resolveAvailableVenue`, `validateTeamRestWindow`, `resolveAvailableReferee`).
  - Unreachable/misleading status guards in `MatchService.finalizeMatch` were fixed so `COMPLETED` and `ABANDONED` states produce clear, distinct errors.
- **Defensive Coding & Null Safety:**
  - Safe `instanceof UserPrincipal` pattern matching in `SecurityEvaluator` and `AuthService`.
  - Input trimming/normalization (`strip()`, `Locale.ROOT`), `Objects.equals(...)` for ID comparisons, and zero `System.out.println()` or `printStackTrace()`.
- **SLF4J Logging Discipline:**
  - Services (`AuthService`, `TournamentService`, `TeamService`, `MatchService`, `FixtureGenerationService`), `DataSeeder`, `GlobalExceptionHandler`, and `JwtAuthenticationFilter` use `@Slf4j`.
  - Logs capture only safe identifiers (IDs, usernames, formats, scores) — **passwords, JWT tokens, and refresh tokens are never logged**.

---

## 3. Code Coverage with JaCoCo

### Configuration
[`backend/pom.xml`](../../backend/pom.xml) configures `org.jacoco:jacoco-maven-plugin` (`0.8.12`) with:
- `prepare-agent` (instruments bytecode during test execution)
- `report` (runs in `test` phase and outputs HTML + XML reports)

### Output Location
- **HTML Report (for browser viewing):** `backend/target/site/jacoco/index.html`
- **XML Report (for SonarQube):** `backend/target/site/jacoco/jacoco.xml`

### How to Interpret JaCoCo Metrics
1. **Instructions (`C0`):** Percentage of Java bytecode instructions executed by tests — measures overall code execution.
2. **Branches (`C1`):** Percentage of `if`/`else`/`switch` true-and-false outcomes exercised — the best indicator of whether edge cases and failure paths are tested.
3. **Lines:** Percentage of source lines executed at least once.
4. **Colors in HTML report:**
   - **Green:** Fully covered line/branch
   - **Yellow:** Partially covered branch (e.g., `if` taken, `else` missed)
   - **Red:** Uncovered code — focus new tests on red/yellow business logic in `service/*` and `security/*` (ignoring boilerplate DTO getters/setters).

---

## 4. SonarQube Readiness

### Configuration
[`sonar-project.properties`](../../sonar-project.properties) at `Sports_tournament/` root configures:
- `sonar.projectKey=sportx-backend`
- `sonar.sources=backend/src/main/java,core-java/src/main/java`
- `sonar.tests=backend/src/test/java,core-java/src/test/java`
- `sonar.java.source=21`
- `sonar.coverage.jacoco.xmlReportPaths=backend/target/site/jacoco/jacoco.xml`
- `sonar.exclusions` for `frontend/node_modules/**`, `frontend/dist/**`, `**/target/**`, `**/.m2/**`

### How to Run a Scan (When SonarQube Server & Scanner Are Available)
```powershell
# 1. Build and generate JaCoCo XML coverage
cd Sports_tournament\backend
mvn -B test

# 2. Run SonarScanner from Sports_tournament root
cd ..
sonar-scanner -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<YOUR_SONAR_TOKEN>
```

### Understanding SonarQube Issue Categories
1. **Bugs (Reliability):** Logic errors that cause wrong runtime behavior (e.g., unreachable conditions like the duplicate check fixed in `MatchService.finalizeMatch`).
2. **Vulnerabilities (Security):** Unsafe secret handling, weak crypto, unvalidated endpoints, or sensitive data exposure.
3. **Security Hotspots:** Security-sensitive code (like CORS rules or CSRF settings) requiring manual review.
4. **Code Smells (Maintainability):** Long methods, duplicated logic, unused imports, magic literals, or commented-out code.
5. **Duplications & Coverage:** Repeated code blocks and untested branches measured via the imported JaCoCo XML report.
