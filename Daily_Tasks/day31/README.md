# Day 31 | Books Management API

[Day 31 final output and recorded API responses](DAY31-FINAL-OUTPUT.md)

Run this Java 21 and Spring Boot 3.3.4 project independently. It uses an in-memory H2 database seeded with Emma and Frankenstein. Restarting resets the catalog. No MySQL setup, login or signing key is needed.

## Start the demo

In PowerShell at the HCL-Training root:

~~~powershell
Set-Location Daily_Tasks/day31
mvn package
java -jar target/day31-run.jar
~~~

On this training PC you can use the existing local dependency cache with **mvn -s ../../Sports_tournament/backend/.m2/settings-sportx.xml package**. The settings file contains a machine-specific path. On other computers use normal Maven settings. Run **mvn test** for tests alone or **mvn spring-boot:run** to start directly. Main class: com.hcl.day31.Day31Application.

- [Swagger UI](http://127.0.0.1:8031/swagger-ui/index.html)
- [Generated OpenAPI document](http://127.0.0.1:8031/v3/api-docs)
- [List books](http://127.0.0.1:8031/api/books)

## Try it in Swagger UI

Expand Books, choose an operation and click **Try it out**. Select **Execute** to see the actual request, response body, headers and status.

| Request | What to demonstrate |
|---|---|
| GET /api/books | 200 and the array ordered by ID |
| GET /api/books/1 | 200 with Emma on a fresh run |
| POST /api/books | 201 with the new ID and a Location header |
| PUT /api/books/{id} | 200 after replacing all four fields |
| DELETE /api/books/{id} | 204 with no body |
| GET the deleted ID | 404 and a JSON error |

Use this JSON for POST. Copy the response ID for PUT, change the price and read it back. Finally, delete just that new ID.

~~~json
{"title":"Persuasion","author":"Jane Austen","isbn":"9780141439686","price":249.50}
~~~

Titles and authors cannot be blank. ISBN accepts ten characters (final X allowed) or thirteen digits without hyphens. This exercise validates the format only. Price must be positive with at most eight integer digits and two decimal places.

For 400 try a negative price. For 405 send PATCH to /api/books/1 from Postman. Send plain text to POST for 415. The automated failure test mocks a service exception to check 500 without exposing internal details. Errors share this shape:

~~~json
{"status":404,"error":"Not Found","message":"Book 999 not found","path":"/api/books/999"}
~~~

## API documentation in this project

API documentation tells a client which operations exist, what to send and how to interpret responses. OpenAPI 3.0 is a machine-readable contract. The JSON lists paths, HTTP methods, parameters, examples and reusable schemas. Swagger is a set of API tools. Swagger UI reads the contract and provides an interactive page.

This is code-first development. Springdoc inspects Spring MVC mappings, types, validation and annotations to generate the document while the app runs. A contract-first team agrees on an OpenAPI file first, then implements and tests against that contract.

| Annotation | How it is used |
|---|---|
| @Tag | Groups operations under Books |
| @Operation | Explains what the operation does |
| @Parameter | Describes the path ID |
| @Schema | Defines DTO fields and example values |
| @ApiResponses and @ApiResponse | List possible HTTP results and their body types |
| @ExampleObject | Supplies request and response examples |

Follow paths ? /api/books ? post ? requestBody and responses. A $ref points to a reusable definition under components. BookController links each error status to the shared ApiError schema. GlobalExceptionHandler produces the corresponding runtime responses.

## Export and validate

In another terminal, working inside Daily_Tasks/day31 while the app is running:

~~~powershell
curl.exe -fsS http://127.0.0.1:8031/v3/api-docs -o openapi.json
npm.cmd install --prefix target/verify --no-audit --no-fund --ignore-scripts @apidevtools/swagger-parser@12 newman@6
node -e "require('./target/verify/node_modules/@apidevtools/swagger-parser').validate('openapi.json').then(s=>console.log(s.openapi)).catch(e=>{console.error(e.message);process.exitCode=1})"
node check-contract.cjs
~~~

Swagger Parser validates the document and resolves references. The additional local check verifies operation IDs, descriptions, path parameters and success responses.

## Postman

Import [Books-API.postman_collection.json](postman/Books-API.postman_collection.json) and run the whole collection in order. The base variable is preconfigured. The create request saves bookId for later calls. Assertions check status codes, stored values and errors. With Newman installed by the previous command you can run it from PowerShell:

~~~powershell
& ./target/verify/node_modules/.bin/newman.cmd run postman/Books-API.postman_collection.json
~~~

## SportX

[SportX contract](sportx-openapi.json) is a separate export of the existing tournament backend. Start that project with its own database and environment configuration. Use [SportX Swagger](http://localhost:8080/swagger-ui/index.html) or [the live SportX contract](http://localhost:8080/v3/api-docs). Log in through /api/v1/auth/login and paste only the returned access token into Authorize. Replace example IDs and dates with values from the running system. Tokens in documentation examples are illustrative.

### Existing SportX operations

| Method | Path | Action |
|---|---|---|
| PUT | /api/v1/users/{id}/role | Assign user role |
| GET | /api/v1/tournaments/{id} | Get Tournament Details |
| PUT | /api/v1/tournaments/{id} | Replace Tournament |
| DELETE | /api/v1/tournaments/{id} | Delete Empty Tournament |
| PATCH | /api/v1/tournaments/{id} | Update Tournament Fields |
| GET | /api/v1/tournaments | List Tournaments |
| POST | /api/v1/tournaments | Create Tournament |
| POST | /api/v1/tournaments/{id}/fixtures/generate | Generate Fixtures |
| POST | /api/v1/teams | Register Team |
| GET | /api/v1/teams/{id}/players | Get Team Players |
| POST | /api/v1/teams/{id}/players | Add Player to Team |
| GET | /api/v1/matches/{id}/score-events | Get Score Events |
| POST | /api/v1/matches/{id}/score-events | Log Score Event |
| POST | /api/v1/matches/{id}/finalize | Finalize Match |
| POST | /api/v1/fixtures | Schedule Fixture |
| POST | /api/v1/auth/register | User Registration |
| POST | /api/v1/auth/refresh | Refresh Access Token |
| POST | /api/v1/auth/logout | Log out |
| POST | /api/v1/auth/login | User Login |
| POST | /api/v1/auth/google | Google Sign-In |
| GET | /api/v1/venues | List Venues |
| GET | /api/v1/tournaments/{tournamentId}/teams | List Tournament Teams |
| GET | /api/v1/tournaments/{tournamentId}/matches | List Tournament Matches |
| GET | /api/v1/tournaments/{id}/pulse | Tournament Pulse |
| GET | /api/v1/teams/{id} | Get Team Details |
| GET | /api/v1/standings/tournament/{tournamentId} | Get Tournament Standings |
| GET | /api/v1/sports | List Sports |
| GET | /api/v1/matches/{id} | Get Match Details |
| GET | /api/v1/matches/live | Get Live Matches |
| GET | /api/v1/auth/me | Get Current User |

## Verification on 21 December 2026

- Java 21 Maven package passed all four Books tests. The error test simulates a failing service.
- The packaged application served the Swagger UI and OpenAPI 3.0.1 JSON on port 8031. Swagger Parser validated both JSON exports.
- Newman completed nine Books requests with 18 passing assertions. In order the statuses were 200, 201, 200, 200, 200, 400, 405, 204 and 404.
- The existing SportX Maven suite passed 53 tests. The test-context export contains 30 operations on 24 paths. These checks do not include a live Google login.

## Project tree

Build output under target is omitted.

~~~text
day31/
  DAY31-FINAL-OUTPUT.md
  check-contract.cjs
  openapi.json
  pom.xml
  postman/
    Books-API.postman_collection.json
  README.md
  sportx-openapi.json
  src/
    main/
      java/
        com/
          hcl/
            day31/
              controller/
                BookController.java
              Day31Application.java
              dto/
                BookRequest.java
                BookResponse.java
              exception/
                ApiError.java
                GlobalExceptionHandler.java
                ResourceNotFoundException.java
              model/
                Book.java
              OpenApiConfig.java
              repository/
                BookRepository.java
              service/
                BookService.java
      resources/
        application.properties
        import.sql
    test/
      java/
        com/
          hcl/
            day31/
              BookControllerTest.java
~~~
