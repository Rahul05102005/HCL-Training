# Days 31-38 verification

Local run on 19 December 2026 with Java 21, Spring Boot 3.3.4 and MySQL 8.0.43. The original project account connected but could not create test databases. An isolated loopback MySQL instance ran on port 33819. Its schemas and server were removed after testing. Existing SportX data was left untouched.

| Day | Evidence |
|---|---|
| 31 | Swagger HTML served by the packaged app. MockMvc exported OpenAPI 3.0.1. The contract checker found 30 operations on 24 paths. |
| 32 | Both apps read back records after JVM restart. Flyway history showed success for SportX V1-V5 and library V1-V2. |
| 33 | Hibernate page query ceiling, failed deletion rollback, duplicate loan rollback and stale inventory update tests passed. |
| 34 | LibraryTest exercises admin create, filtered listing, invalid and valid edits, delete and 404. Team review covers validation and ownership. |
| 35 | Tournament CRUD, paging, validation and missing ID checks passed in Newman. |
| 36 | Demo path exercised through HTTP. Review notes and backlog prepared. No timed presentation performed. |
| 37 | Missing identity, denied roles, foreign roster writes and unassigned referee checks passed. Public student details are redacted. |
| 38 | Login, expiry, tampering, grant rotation, logout and replay checks passed. |

## Builds and coverage

- SportX Maven package passed with 53 tests, zero failures, errors or skips. Library package passed with two tests. Both use H2 for automated tests. Real MySQL was checked separately.
- Frontend npm run build passed. Browser interaction and live external Google authentication were not exercised.
- Newman 6.2.3 ran the checked-in collection on the seeded SportX test server. All 23 HTTP assertions passed. A temporary eight-second access lifetime supplied an expired JWT, then the server restarted with its normal five-minute lifetime and the same signing key.
- The broader MockMvc pass found a read guard incorrectly blocking completed match details. After removing it from GET, the final Maven suite passed, including the guard against additional scores. Newman ran before this final read fix and documentation cleanup. Its collection does not call that GET.
- The Books HTTP checks covered admin creation, reader denial on create, borrowing, duplicate 409, refresh, revocation and persistence of the corrected copy count. The test harness was corrected to accept empty 201 and plain-text error responses.

## Reproduce

From Sports_tournament/backend use mvn -s .m2/settings-sportx.xml package with the existing local core artifact. For Books use mvn -s .m2/settings-sportx.xml -f ../../Daily_Tasks/day32/books-api/pom.xml package. Run npm run build from Sports_tournament/frontend. The collection setup is in README.md. Use the project startup instructions for http://localhost:8080/swagger-ui.html.

## Changes

New endpoints are POST /api/v1/auth/logout and PUT /api/v1/users/{id}/role. Login and refresh now issue rotating opaque grants. Registration defaults to VIEWER and supports TEAM_MANAGER. Fixture creation, scoring and finalization verify ownership or assignment. Team rosters hide student identifiers, and public search covers names and positions. V4 adds version columns with zero defaults. V5 adds indexed refresh grant storage. See COMMITS.md for staging suggestions.

## File inventory

Git status at verification time. M indicates modified and ?? indicates new.

~~~text
 M Sports_tournament/README.md
 M Sports_tournament/backend/src/main/java/com/sportx/backend/config/OpenApiConfig.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/config/SecurityConfig.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/controller/AuthController.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/controller/MatchController.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/controller/TeamController.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/dto/auth/RefreshTokenRequest.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/dto/auth/RegisterRequest.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/dto/team/TeamCreateRequest.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/entity/MatchEntity.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/entity/TournamentEntity.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/exception/GlobalExceptionHandler.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/repository/PlayerRepository.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/security/JwtAuthenticationFilter.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/security/JwtTokenProvider.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/security/SecurityEvaluator.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/service/AuthService.java
 M Sports_tournament/backend/src/main/java/com/sportx/backend/service/MatchService.java
 M Sports_tournament/backend/src/main/resources/application.yml
 M Sports_tournament/backend/src/test/java/com/sportx/backend/AuthControllerTest.java
 M Sports_tournament/backend/src/test/java/com/sportx/backend/SportXQualityIntegrationTest.java
 M Sports_tournament/backend/src/test/java/com/sportx/backend/TournamentControllerTest.java
 M Sports_tournament/docs/day15/product-backlog.md
 M Sports_tournament/frontend/src/api/client.ts
 M Sports_tournament/frontend/src/components/Navbar.tsx
?? Daily_Tasks/day31/README.md
?? Daily_Tasks/day31/check-contract.cjs
?? Daily_Tasks/day31/openapi.json
?? Daily_Tasks/day32/README.md
?? Daily_Tasks/day32/books-api/pom.xml
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/Author.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/Book.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/BookController.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/BookRepository.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/BookService.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/BooksApplication.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/LibrarySecurity.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/Loan.java
?? Daily_Tasks/day32/books-api/src/main/java/com/hcl/books/RefreshGrants.java
?? Daily_Tasks/day32/books-api/src/main/resources/application.properties
?? Daily_Tasks/day32/books-api/src/main/resources/db/migration/V1__library.sql
?? Daily_Tasks/day32/books-api/src/main/resources/db/migration/V2__refresh_grants.sql
?? Daily_Tasks/day32/books-api/src/test/java/com/hcl/books/LibraryTest.java
?? Daily_Tasks/day32/books-api/src/test/resources/application.properties
?? Daily_Tasks/day33/README.md
?? Daily_Tasks/day34/AI-USAGE.md
?? Daily_Tasks/day34/README.md
?? Daily_Tasks/day35/README.md
?? Daily_Tasks/day36/DEMO-GUIDE.md
?? Daily_Tasks/day36/README.md
?? Daily_Tasks/day36/RETROSPECTIVE.md
?? Daily_Tasks/day36/SPRINT-3-REVIEW.md
?? Daily_Tasks/day37/README.md
?? Daily_Tasks/day38/COMMITS.md
?? Daily_Tasks/day38/JWT-FLOW.md
?? Daily_Tasks/day38/README.md
?? Daily_Tasks/day38/SportX.postman_collection.json
?? Daily_Tasks/day38/VERIFICATION.md
?? Sports_tournament/backend/src/main/java/com/sportx/backend/controller/UserController.java
?? Sports_tournament/backend/src/main/java/com/sportx/backend/security/RefreshGrants.java
?? Sports_tournament/backend/src/main/resources/db/migration/V4__concurrent_updates.sql
?? Sports_tournament/backend/src/main/resources/db/migration/V5__refresh_grants.sql
~~~
