# Day 35 | Project build day for Service 1

Complete Tournament Management by tracing a request from HTTP through a transaction to JPA, then test what happens when a write fails. [Final output](DAY35-FINAL-OUTPUT.md) ? [Self-review](CODE-REVIEW.md) ? [Live evidence](evidence/http.json)

## Where the code lives

The existing `pom.xml` compiles [SportX Java sources](../../Sports_tournament/backend/src/main/java/com/sportx/backend/) directly. This keeps the daily exercise and production implementation in sync.

| Layer | Responsibility |
|---|---|
| controller/TournamentController | Bind URLs and DTOs, invoke validation, enforce role and ownership guards and return HTTP responses. |
| dto/tournament | Separate required create/replace fields, optional patch fields and public response schemas. |
| service/TournamentService | Use constructor-injected dependencies to enforce dates, capacities, formats and reference rules. |
| service/FixtureGenerationService | Write the schedule, matches and tournament status in a transaction. |
| repository/TournamentRepository | Use JpaRepository, parameterized JPQL, pagination, entity graphs and row locks. |
| entity/TournamentEntity | Map generated IDs, version, sport, organizer and teams to the existing schema. |
| exception/GlobalExceptionHandler | Convert validation failures, missing records and conflicts to problem JSON. |

`src/main/resources/application.yml` configures the isolated demo. `src/test/java/com/hcl/day35` contains the integration and paging tests. `tools/TournamentAudit.java` checks the running server.

## Run from HCL-Training

Use Java 21 and Maven 3 in PowerShell. Install the shared core before building Day 35. Once built, each run JAR is standalone. The default isolated H2 database resets when you stop the JVM. The test profile uses the existing SportX seeder and Hibernate create-drop against H2 only. Never point this profile at persistent data. Use the normal backend for MySQL.

```powershell
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Sports_tournament/core-java/pom.xml install -DskipTests
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Daily_Tasks/day35/pom.xml package
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:SPORTX_JWT_SECRET = [Convert]::ToBase64String($bytes)
java -jar Daily_Tasks/day35/target/day35-run.jar
```

Main class: com.sportx.backend.SportXBackendApplication. Open [Swagger UI](http://127.0.0.1:8035/swagger-ui.html) or [OpenAPI JSON](http://127.0.0.1:8035/v3/api-docs). Stop with Ctrl+C. Replace package with test to run only the Maven tests.

## Exercise

Import [Day35.postman_collection.json](Day35.postman_collection.json) into Postman and run it in order. Set the Postman password variable to local-review-only or your SPORTX_DEMO_PASSWORD override.

POST http://127.0.0.1:8035/api/v1/auth/login with Content-Type application/json

```json
{
  "username": "admin",
  "password": "local-review-only"
}
```

Expected: 200 with data.accessToken and data.refreshToken. Use the access value in Swagger Authorize.





## Verify the build

Run these from the repository root after installing the core module. The tests generate their own temporary JWT key.

```powershell
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Daily_Tasks/day35/pom.xml test
mvn -s Sports_tournament/backend/.m2/settings-sportx.xml -f Sports_tournament/backend/pom.xml test
```

In another terminal while the JAR runs, use `java Daily_Tasks/day35/tools/TournamentAudit.java`. For a manual check, GET `/api/v1/tournaments?status=UPCOMING&search=Cup&size=5`. Both filters must match. Repeat with size 101 to see a 400 response.
