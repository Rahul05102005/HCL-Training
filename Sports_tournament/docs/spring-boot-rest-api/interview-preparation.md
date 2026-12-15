# SportX Module 6 interview preparation

## Spring Core

**What is IoC?** The framework creates and manages objects instead of application code controlling every object lifecycle.

**What is dependency injection?** A component receives the collaborators it needs. SportX services use constructor injection, which makes required dependencies visible and testable.

**What is a Spring bean? What scope does SportX use?** A bean is an object managed by Spring. Stateless controllers/services use the default singleton scope so one instance can serve many requests safely.

**How does a bean lifecycle hook appear here?** `DataSeeder` implements `CommandLineRunner`, so its `run` method executes after application startup in dev/test profiles.

## Spring Boot and configuration

**What does auto-configuration do?** It configures common beans based on the classpath and settings; SportX uses starters for Web, JPA, Security, Validation, and testing.

**How does SportX keep environments separate?** Shared settings live in `application.yml`; dev/prod profiles override behavior; tests use H2 via `application-test.yml`. DB credentials and production JWT secret come from environment variables.

**Why use Flyway with Hibernate validate?** Flyway applies versioned schema migrations. Hibernate verifies entity/schema compatibility without silently changing production tables.

## REST and DTOs

**What is the difference between POST and PUT?** POST creates a subordinate resource or executes a command. PUT replaces a resource representation idempotently. SportX uses POST for match finalization because it is an explicit business action.

**Why return 201 when creating a user/team/tournament?** The request creates a resource; 201 communicates creation. Reads and completed actions return 200.

**Why use DTOs?** They define a stable API contract, avoid exposing persistence fields, and prevent entity serialization from traversing relationships indefinitely.

**Why are there no generic delete endpoints?** Current SportX flows do not require deletion. Adding one only to demonstrate a verb would create an unsupported product capability.

## Validation and errors

**Where is request validation performed?** `@Valid` triggers constraints on request DTOs before service invocation; stored-data checks remain in services.

**What does `@RestControllerAdvice` do?** It translates exceptions from controllers/services into consistent HTTP statuses and safe JSON errors.

**Why is a generic 500 message important?** It prevents implementation details, database errors, or secrets from reaching API clients while full exceptions remain in server logs.

**Does SportX use RFC Problem Details?** It uses its existing `ApiErrorResponse` envelope for frontend compatibility. It has similar status/title/detail/path information but is not the RFC media type.

## OpenAPI

**What are OpenAPI and Swagger UI?** OpenAPI is a machine-readable description of the API; Swagger UI renders it into an interactive page for exploring and calling endpoints.

**Where do you inspect SportX docs?** `/v3/api-docs` returns JSON; `/swagger-ui.html` provides the interactive UI.

## JPA and transactions

**What does `JpaRepository` provide?** Common persistence operations and paging/sorting support without writing repetitive CRUD SQL.

**Why make many entity relationships lazy?** They avoid loading large related object graphs unless needed. DTO mapping must occur inside a transaction or use an explicit fetch query.

**Why is match finalization transactional?** The match result and standings must succeed or roll back together, so the database cannot retain a completed match with stale standings.

**How does pagination work for tournaments?** The repository returns a `Page`, the API sorts by start date, caps page size, and sends metadata headers while preserving the list response expected by existing clients.

## Architecture and security

**Describe a SportX request.** A controller validates and binds JSON, a service performs business rules and transaction coordination, a repository loads/saves JPA entities, and a response DTO is wrapped in `ApiResponse`.

**How are private endpoints protected?** Spring Security is stateless, validates bearer JWTs, and applies role/ownership checks.

**How is Google sign-in verified?** The browser sends the ID token; the backend checks it with Google's tokeninfo endpoint, then validates issuer, configured audience, subject, and verified email before using the identity.
