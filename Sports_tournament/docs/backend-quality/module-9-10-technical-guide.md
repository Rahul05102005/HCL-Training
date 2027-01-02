# SportX Modules 9–10 Technical Guide

This guide explains the implemented logging, monitoring, SOLID principles, and design patterns using the current SportX code. It is written as a short review and interview reference.

## Module 9 — Logging and monitoring

### SLF4J and Logback

SLF4J is the logging API that SportX classes call. Logback is the logging implementation that formats and writes those events. `@Slf4j` supplies a logger named `log` to a class.

```java
log.info("Finalized matchId={} with score {}-{}", matchId, homeScore, awayScore);
```

The `{}` placeholders defer string formatting until the event is written. The message gives operations staff a useful match identifier without logging request bodies or credentials.

SportX configures its appenders in `backend/src/main/resources/logback-spring.xml`:

- **Console appender:** useful for local runs and container logs.
- **Rolling file appender:** writes `logs/sportx-backend.log`, archives by day, rolls files at 10 MB, retains 14 days, and caps archives at 500 MB.
- **Profiles:** development uses DEBUG for `com.sportx`; production uses INFO for the application and WARN for Spring Security.
- **Pattern:** timestamp with offset, level, thread, shortened logger/class name, message, and stack trace.

The `backend/.gitignore` entry excludes generated log files.

### Log levels in SportX

| Level | Use | SportX example |
| --- | --- | --- |
| TRACE | Very detailed but low-volume troubleshooting | A fixture strategy was resolved for a normalized format key in `FixtureFormatStrategyRegistry`. |
| DEBUG | Diagnostic details useful in development | Existing token-validation and refresh-rotation diagnostics. Rejected JWT details never include the token or provider exception message. |
| INFO | Important successful business events | Match finalization, fixture generation, team registration, and successful authentication. |
| WARN | A recoverable event requiring attention | Rejected password authentication, duplicate jersey registration, or an unsupported fixture strategy. |
| ERROR | Unexpected failure requiring investigation | `GlobalExceptionHandler` reports an unhandled API exception with stack frames. |

Expected input validation failures are usually returned to the client without an application log entry. Logging every malformed request would create noise. Warnings are added at selected operational boundaries where the event is useful.

### Safe logging

SportX does not log passwords, JWTs, refresh tokens, authorization headers, API keys, or request/response bodies. Failed password login logs only a reason class, not the submitted username. A rejected JWT log includes a request path and exception class, not the rejected token or the exception message.

Unexpected exception messages can contain SQL, user input, or secrets. `GlobalExceptionHandler.safeStackTrace` copies exception stack frames and cause/suppressed frames while replacing their messages with exception class names. The test `GlobalExceptionHandler500Test` injects a message containing `password=secret`, captures the application log, and asserts that the sensitive text is absent.

### Actuator and metrics

`spring-boot-starter-actuator` and Micrometer expose three web endpoints:

| Endpoint | Access | Purpose |
| --- | --- | --- |
| `GET /actuator/health` | Public; details hidden | Liveness/readiness status. Spring Boot includes the configured DataSource health contributor. Docker Compose continues to call this endpoint. |
| `GET /actuator/info` | ADMIN | Non-sensitive application name, description, Java version, and Maven build information. |
| `GET /actuator/metrics/**` | ADMIN | Available measurements such as `jvm.memory.used` and `hikaricp.connections.active`. |

Other actuator paths are denied by `SecurityConfig`; environment and configuration endpoints are not exposed. Spring Boot/Micrometer instrument JVM memory and garbage collection, process uptime, HTTP request counts and durations, and the Hikari connection pool. The test `ActuatorSecurityIntegrationTest` verifies health, database contributor presence, info content, access control, a JVM metric, and a Hikari metric.

Prometheus and Grafana are not configured. Metrics can be read from the protected endpoint; no external monitoring server is part of this project.

## Module 10 — SOLID principles

### Single Responsibility Principle (SRP)

**Interview answer:** A class should have one primary reason to change.

`MatchService` owns match queries, score events, and match finalization. Fixture creation and scheduling checks now live in `MatchFixtureSchedulingService`, which validates tournament dates, teams, venue clashes, team rest windows, and referee conflicts before saving a fixture and its match. This separation makes scheduling rules easier to find and change without altering score/finalization behavior.

`MatchService.createFixture` preserves its method and delegates to the new component, so existing callers and REST response types remain stable. The transaction is on the new Spring service method, across fixture and match persistence.

### Open/Closed Principle (OCP)

**Interview answer:** Add a new behavior through an extension point while keeping stable selection code unchanged.

The scoring-rule factory already uses registered implementations. Fixture generation now uses the same idea:

```java
public interface FixtureFormatStrategy {
    String format();
    List<PlannedFixture> buildSchedule(List<TeamEntity> teams);
}

registry.register(newCupFormatStrategy);
```

`FixtureFormatStrategyRegistry` normalizes keys and looks up a strategy. `ROUND_ROBIN`, `KNOCKOUT`, and `HYBRID` are still supported. A duplicate format registration is rejected; an unsupported requested format becomes a clear `BadRequestException`. The registry tests cover both cases.

### Liskov Substitution Principle (LSP)

**Interview answer:** Any implementation of a contract should be usable where that contract is expected without breaking the caller’s assumptions.

Football, cricket, and basketball scoring rules implement `ScoringRule`; fixture algorithms implement `FixtureGenerator`. A caller can work with the contract and not depend on a particular sport or tournament format. Existing scoring and fixture tests continue to pass.

### Interface Segregation Principle (ISP)

**Interview answer:** Keep interfaces small so a class only depends on operations it needs.

SportX has focused contracts: `ScoringRule` for scoring, `FixtureGenerator` for core fixture generation, `FixtureScheduling` for API fixture scheduling, and `IdentityTokenVerifier` for external identity token checks. None requires an implementation to provide unrelated operations.

### Dependency Inversion Principle (DIP)

**Interview answer:** High-level workflows should depend on useful abstractions, and concrete dependencies should enter through a composition boundary.

The Core Java `TournamentService` receives `Repository<T, Long>` implementations and `SchedulingService` through its constructor. Its no-argument constructor still creates the original in-memory repositories, so existing callers retain the same default behavior. `CoreJavaTest.coreServiceUsesInjectedRepositoryImplementation` supplies a tracking repository and confirms the service uses it.

In the backend, `MatchService` uses the `FixtureScheduling` interface, `AuthService` uses `IdentityTokenVerifier`, and persistence services use Spring Data repository interfaces. Constructor injection keeps these dependencies explicit and replaceable in tests.

## Patterns used in SportX

| Pattern | Simple explanation | SportX example |
| --- | --- | --- |
| Repository | Hides persistence operations behind a data-access contract. | `TournamentRepository extends JpaRepository<TournamentEntity, Long>` and Core Java’s `Repository<T, ID>` / `InMemoryRepository`. |
| Factory | Selects or returns an implementation based on a key. | `ScoringRuleFactory.getRule(sportCode)` returns a registered scoring rule. |
| Singleton | One managed instance is used within a container scope. | Spring’s default singleton scope for `@Service` and `@Component` beans such as `AuthService` and `GoogleTokenVerifier`. This is container-managed, not a hand-written static singleton. |
| Adapter | Converts an external system’s contract into the application’s contract. | `GoogleTokenVerifier` validates Google token-info responses and returns provider-neutral `VerifiedIdentity` through `IdentityTokenVerifier`. |
| Strategy | Makes a behavior replaceable behind a shared interface. | `FixtureFormatStrategy` describes a pairing algorithm; its format key selects a registered round-robin, knockout, or hybrid implementation. `ScoringRule` is another example. |
| Builder | Constructs an object through named, chainable values. | `MatchEntity.builder().fixture(fixture).homeScore(0).awayScore(0).matchStatus("SCHEDULED").build()` uses Lombok’s builder generation. |

Entity-to-DTO mappers convert data shapes; SportX does not present them as Adapter pattern examples.

## Tests to show in a review

1. `ActuatorSecurityIntegrationTest`: health visibility, database contributor, protected info/metrics, JVM and Hikari metrics.
2. `GlobalExceptionHandler500Test`: safe API problem response and no secret-like exception text in captured logs.
3. `FixtureFormatStrategyRegistryTest`: custom registration, case normalization, duplicate registration, and unsupported format.
4. `FixtureGenerationServiceTest`: existing ROUND_ROBIN, KNOCKOUT, and HYBRID schedules.
5. `CoreJavaTest.coreServiceUsesInjectedRepositoryImplementation`: constructor injection and repository substitution.
6. `AuthServiceTest` and `GoogleTokenVerifierTest`: provider-neutral mock boundary and Google-specific token translation.

For the full audit score and test environment limits, see [module-9-10-implementation-audit.md](module-9-10-implementation-audit.md).
