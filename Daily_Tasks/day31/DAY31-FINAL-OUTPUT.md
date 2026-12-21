# Day 31 | API documentation

**Outcome:** The Books application serves five REST operations and an OpenAPI 3.0.1 contract. Swagger UI loaded from the packaged application. All nine Postman requests passed, including checks for invalid input, unsupported methods and a deleted record.

[Run guide](README.md) ? [Books contract](openapi.json) ? [Postman collection](postman/Books-API.postman_collection.json) ? [SportX contract](sportx-openapi.json)

## A. Objective and implementation

Document a working Spring Boot API and check that the published contract matches its behavior. The controller uses @Tag and @Operation to describe operations, @Parameter for IDs, @Schema for data types and @ExampleObject for sample payloads. @ApiResponses groups the possible results. Springdoc generates the contract from the application.

The application validates title, author, ISBN format and price. BookService manages transactions and maps saved records to response DTOs. GlobalExceptionHandler returns status, error, message and path for failed requests.

## B. Files and responsibilities

Java sources are under [com.hcl.day31](src/main/java/com/hcl/day31/).

| File | Responsibility |
|---|---|
| Day31Application.java and OpenApiConfig.java | Start Spring Boot and supply the API title, contact and version |
| controller/BookController.java | Expose and document the five operations |
| dto/BookRequest.java and dto/BookResponse.java | Validate input and describe output |
| model/Book.java and repository/BookRepository.java | Map records and perform JPA operations |
| service/BookService.java | Implement the catalog operations |
| exception/ApiError.java, GlobalExceptionHandler.java and ResourceNotFoundException.java | Produce consistent errors |
| [BookControllerTest.java](src/test/java/com/hcl/day31/BookControllerTest.java) | Verify CRUD, error handling and Swagger |
| [pom.xml](pom.xml) | Configure Java 21, Spring Boot 3.3.4, Springdoc 2.5.0, validation, JPA, H2, Lombok and tests |
| [application.properties](src/main/resources/application.properties) and [import.sql](src/main/resources/import.sql) | Configure port 8031 and seed the catalog |
| [check-contract.cjs](check-contract.cjs) | Check paths, references and operation metadata |

## C. Initial database output

H2 runs in memory and resets on restart. No MySQL credentials are required. The first GET /api/books returned these records:

~~~json
[
  {
    "id": 1,
    "title": "Emma",
    "author": "Jane Austen",
    "isbn": "9780141439587",
    "price": 299
  },
  {
    "id": 2,
    "title": "Frankenstein",
    "author": "Mary Shelley",
    "isbn": "9780141439471",
    "price": 349
  }
]
~~~

## D. Recorded HTTP responses

The collection saved the generated ID from POST and used it for subsequent requests. The table shows the actual paths from this run.

| Step | Request | HTTP |
|---|---|---:|
| List books | GET /api/books | 200 |
| Create book | POST /api/books | 201 |
| Read by ID | GET /api/books/3 | 200 |
| Replace book | PUT /api/books/3 | 200 |
| Read saved edit | GET /api/books/3 | 200 |
| Invalid body | POST /api/books | 400 |
| Unsupported method | PATCH /api/books/3 | 405 |
| Delete book | DELETE /api/books/3 | 204 |
| Missing book | GET /api/books/3 | 404 |

### Create and read

POST returned the following record. GET by ID returned the same fields.

~~~json
{
  "id": 3,
  "title": "Persuasion",
  "author": "Jane Austen",
  "isbn": "9780141439686",
  "price": 249.5
}
~~~

### Update and verify

PUT replaced the record. A separate GET confirmed the saved price.

~~~json
{
  "id": 3,
  "title": "Persuasion",
  "author": "Jane Austen",
  "isbn": "9780141439686",
  "price": 199
}
~~~

### Validation, method errors and deletion

Invalid input returned 400.

~~~json
{
  "status": 400,
  "error": "Bad Request",
  "message": "title must not be blank",
  "path": "/api/books"
}
~~~

PATCH returned 405 because the API supports full replacement with PUT.

~~~json
{
  "status": 405,
  "error": "Method Not Allowed",
  "message": "Unsupported HTTP method",
  "path": "/api/books/3"
}
~~~

DELETE returned 204 with an empty body. Reading the deleted ID then returned 404.

~~~json
{
  "status": 404,
  "error": "Not Found",
  "message": "Book 3 not found",
  "path": "/api/books/3"
}
~~~

## E. Verification evidence

| Check | Result |
|---|---|
| Maven package and BookControllerTest | 4 passed, 0 failures, 0 errors, 0 skipped |
| Packaged JAR | Started on loopback and served Swagger UI |
| OpenAPI | Live JSON matched the saved export. Swagger Parser validated the contract |
| Newman | 9 HTTP requests, 18 assertions passed, 0 failed or pending |
| SportX Maven suite | 53 passed, 0 failures, 0 errors, 0 skipped |

The 500 test uses a mocked service failure to check that internal details stay private. No live failure was induced. The controller tests also cover unsupported media type 415. The Maven results come from the Day 31 build logs. The HTTP examples above were captured in a separate Newman run for this report.

## F. SportX documentation

The [SportX export](sportx-openapi.json) contains 30 operations on 24 paths covering authentication, user roles, tournaments, teams, players, fixtures, matches, scoring, standings and tournament statistics. The [endpoint inventory](README.md#existing-sportx-operations) lists each method and path. Swagger Parser validated the separate export. Documentation changes retained existing access controls. Live Google sign-in was outside the verification run.

## G. Run the demonstration

From the repository root in PowerShell:

~~~powershell
Set-Location Daily_Tasks/day31
mvn package
java -jar target/day31-run.jar
~~~

Main class: com.hcl.day31.Day31Application. Open [Swagger UI](http://127.0.0.1:8031/swagger-ui/index.html) or [live OpenAPI JSON](http://127.0.0.1:8031/v3/api-docs). Run the linked Postman collection in order against the local server. The [README](README.md) includes export and validation commands.

## H. Learning outcome

OpenAPI describes the contract, Swagger UI makes it interactive, and Postman checks the running implementation. During this exercise Swagger UI loaded even though a schema reference was missing. Explicitly referencing ApiError in the response annotations fixed the export. The regression test now checks that the schema exists.
