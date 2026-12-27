# SportX – Backend Testing Guide

This guide explains how **SportX** structures and executes automated tests using **JUnit 5**, **Mockito**, **Spring Boot Test**, **MockMvc**, and **Testcontainers**, in simple terms you can walk through during your HCL technical review.

---

## 1. Unit Testing vs. Integration Testing

| Feature | Unit Test | Integration Test |
|---|---|---|
| **Scope** | Single class or method in isolation (e.g., `AuthService`, `StandingService`) | Full Spring application context, controllers, services, security, JPA, and DB |
| **Dependencies** | Replaced with Mockito `@Mock` objects | Real Spring beans, MockMvc HTTP layer, real JPA repositories & Flyway/DB |
| **Speed** | Very fast (milliseconds) | Slower (seconds, starts Spring Boot context) |
| **Examples in SportX** | `FixtureGenerationServiceTest`, `AuthServiceTest`, `StandingServiceTest`, `TeamServiceTest`, `JwtTokenProviderTest`, `ResponseMapperTest` | `AuthControllerTest`, `TournamentControllerTest`, `SportXQualityIntegrationTest`, `MatchLifecycleIntegrationTest`, `SportXMySqlContainerIntegrationTest`, `GlobalExceptionHandler500Test` |

---

## 2. Core Testing Tools Used in SportX

### JUnit 5 (`org.junit.jupiter`)
- Test lifecycle & assertions framework (`@Test`, `@BeforeEach`, `assertEquals`, `assertThrows`, `assertTrue`).
- Example (`core-java` & `backend`): `ScoringRuleStrategyTest`, `StandingServiceTest`.

### Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`, `when`, `verify`)
- Creates lightweight fake versions of dependencies (such as repositories) so service business logic can be tested without starting a database.
- Example from [`StandingServiceTest.java`](../../backend/src/test/java/com/sportx/backend/StandingServiceTest.java):
  ```java
  @ExtendWith(MockitoExtension.class)
  class StandingServiceTest {
      @Mock
      private StandingRepository standingRepository;
      // Injects mock via constructor in @BeforeEach
  }
  ```

### `@SpringBootTest` & `@ActiveProfiles("test")`
- Boots the full Spring Boot application context (`SportXBackendApplication`) for integration tests.
- `@ActiveProfiles("test")` switches tests to [`application-test.yml`](../../backend/src/test/resources/application-test.yml), which uses an isolated in-memory H2 database (`jdbc:h2:mem:sportxdb_test;MODE=MySQL`) so automated tests **never modify or delete your live `sportx_db` MySQL data**.

### `@AutoConfigureMockMvc` & `MockMvc`
- Lets integration tests send real HTTP requests (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) through Spring Security filters, Jakarta `@Valid` validation, controllers, services, repositories, and `GlobalExceptionHandler` without needing an external browser or Tomcat port.
- Example from [`MatchLifecycleIntegrationTest.java`](../../backend/src/test/java/com/sportx/backend/MatchLifecycleIntegrationTest.java):
  - Tests `POST /api/v1/auth/login` → extracts real JWT → calls `GET /api/v1/auth/me` with `Authorization: Bearer ...` (`200 OK`) and invalid JWT (`401 Unauthorized`).
  - Tests `POST /api/v1/matches/{id}/score-events` (`201 Created` for referee, `403 Forbidden` for player, `401` unauthenticated, `400` invalid team) and `POST /api/v1/matches/{id}/finalize` updating standings.

### Testcontainers (`MySQLContainer`)
- Configured in [`pom.xml`](../../backend/pom.xml) (`org.testcontainers:junit-jupiter` and `org.testcontainers:mysql`) and demonstrated in [`SportXMySqlContainerIntegrationTest.java`](../../backend/src/test/java/com/sportx/backend/SportXMySqlContainerIntegrationTest.java).
- Spins up a disposable real **MySQL 8.0** Docker container, runs all Flyway migrations (`V1`–`V5`), validates Hibernate `ddl-auto: validate`, and tests `GET /api/v1/tournaments`.
- Annotated with `@Testcontainers(disabledWithoutDocker = true)` so builds still pass cleanly on machines where Docker Desktop / WSL 2 is not active.

---

## 3. How to Run Tests

From `Sports_tournament/`:

1. **Run Pure Core Java Tests (and install module):**
   ```powershell
   cd core-java
   mvn -B test install
   ```
2. **Run All Backend Unit + Integration Tests + Generate JaCoCo Report:**
   ```powershell
   cd ..\backend
   mvn -B test
   ```
3. **Run a Specific Test Class:**
   ```powershell
   mvn -B -Dtest=MatchLifecycleIntegrationTest test
   ```

---

## 4. How to Read Test Results

Maven Surefire prints a summary per class and overall totals:
```text
Tests run: X, Failures: 0, Errors: 0, Skipped: 0
```
- **Failures:** An assertion (`assertEquals`, `status().isOk()`, etc.) did not match expected behavior.
- **Errors:** An unexpected runtime exception occurred while setting up or executing the test.
- **Skipped:** Test skipped intentionally (for example, `SportXMySqlContainerIntegrationTest` when Docker is unavailable locally).
- **Detailed XML/text reports:** `backend/target/surefire-reports/`.
