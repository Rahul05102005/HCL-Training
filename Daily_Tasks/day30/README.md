# Day 30 – Validation & Error Handling

Today I extended Day 29 with Bean Validation, ISBN checksum validation and consistent API errors. The Books API remains an independent Spring Boot 3.3.4 application using Java 21. SportX keeps its existing database-backed application and security rules.

## Bean Validation

Validation checks incoming data before it is stored. Bean Validation lets a DTO declare its rules. Spring calls a validator when the controller receives a body annotated with `@Valid`.

| Annotation | Purpose |
| --- | --- |
| @NotBlank | Rejects null, empty and whitespace-only text |
| @Email | Checks the format of an email address |
| @Size | Limits text length or collection size |
| @Positive | Requires a number greater than zero |
| @Future | Requires a date after today |
| @NotNull | Requires a value |
| @Min | Sets a minimum numeric value |

BookRequest requires a title, author, category, price, year and ISBN. PATCH uses BookUpdateRequest, where constraints accept an omitted value but reject an invalid supplied value. The service checks the publication year against the current year and validates the merged book before changing it. NestedBookRequest gets its author from the URL. AuthorRequest validates the author name.

Email and future-date rules fit registration better than books. RegistrationExample demonstrates them with validation groups, and SportX already validates account email addresses and future tournament or fixture dates.

## Custom ISBN validation

`@ValidIsbn` links a field to IsbnValidator using `@Constraint`. ConstraintValidator is the interface Spring's validation provider calls to decide whether a value is acceptable.

1. Remove spaces and hyphens.
2. ISBN-10 accepts nine digits and a final digit or X. Multiply by descending weights from 10 to 1, with X treated as 10. The sum must divide by 11.
3. ISBN-13 uses the 978 or 979 prefix and thirteen digits. Multiply every digit by alternating weights 1 and 3. The sum must divide by 10.
4. The custom validator accepts null and blank values, leaving the required-field rule to @NotBlank. The checks reject invalid characters, wrong lengths and incorrect checksums.

For example, 0-306-40615-2 and 978-0-306-40615-7 are valid. Changing the last digit breaks the checksum. The optional PATCH ISBN has a separate nonblank rule when supplied.

## Validation groups

Groups let one DTO have different requirements depending on the operation. OnCreate requires a name. OnUpdate permits an omitted name, while both groups enforce the length, email and future-date rules. RegistrationExample is a separate exercise tested with a Jakarta validator.

```java
validator.validate(example, OnCreate.class);
validator.validate(example, OnUpdate.class);
```

The Books API uses separate request DTOs to keep its required fields easy to understand. Explicit null and an omitted PATCH field both retain the existing value.

## Global exception handling and ProblemDetail

`@RestControllerAdvice` makes one class responsible for exceptions raised across REST controllers. Each `@ExceptionHandler` selects the response for an exception type. The controller can focus on the request and call the service normally.

ProblemDetail follows the problem-details format introduced by RFC 7807. It has type, title, status, detail and instance. The handler adds timestamp and a fieldErrors array for validation failures. Each array element contains a field and a message. The response type is application/problem+json, including errors raised during XML negotiation.

| Situation | Exception | Status |
| --- | --- | --- |
| Invalid body fields | MethodArgumentNotValidException | 400 |
| Constraint violations | ConstraintViolationException | 400 |
| Malformed JSON or wrong input type | HttpMessageNotReadableException | 400 |
| Invalid business input | IllegalArgumentException or existing bad-request exception | 400 |
| Missing book or author | ResourceNotFoundException | 404 |
| Requested response type is unavailable | HttpMediaTypeNotAcceptableException | 406 |
| Duplicate registration or existing resource conflict | Existing conflict exception | 409 |
| Unsupported request media type | HttpMediaTypeNotSupportedException | 415 |
| Unexpected error | Exception | 500 |

The 500 handler logs the exception on the server and returns a generic message to the client. The exercise uses a mocked failing service to verify that behavior. There is no public crash endpoint.

## SportX validation

The existing authentication, tournament, team, player, fixture and match request DTOs already use Bean Validation. Every controller body parameter already has @Valid. Registration keeps its existing password and email rules, Google login's optional email is now checked, jersey numbers retain the 1–99 range, match finalization rejects negative scores, and fixture IDs and schedules retain their existing checks.

The new `@ValidTournamentDates` annotation sits on TournamentCreateRequest, used by POST and PUT. TournamentDateValidator compares start and end dates and attaches a clear message to endDate if the range is reversed. Missing dates are handled by @NotNull. PATCH may provide a single date, so the transactional service checks the merged dates using the same range helper. The existing global handler retains details for current clients and adds structured fieldErrors. Its existing conflict and security handlers remain active.

An existing conflict is duplicate account registration. For example, registering an existing username returns 409 with a ProblemDetail such as:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Username is already taken",
  "instance": "/api/v1/auth/register",
  "message": "Username is already taken",
  "timestamp": "2026-12-19T10:35:00"
}
```

## Test the Books API

From the HCL-Training root:

```powershell
mvn -f Daily_Tasks/day30/books-api/pom.xml spring-boot:run
```

The base URL is http://localhost:8084. Import [Books API Day 30](postman/Books_API_Day30.postman_collection.json) in Postman. Run the requests in order. The create request stores bookId for the replacement and PATCH tests.

POST /api/v1/books with Content-Type application/json and Accept application/json.

```json
{
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "category": "Programming",
  "price": 650,
  "publishedYear": 2018,
  "isbn": "9780134685991"
}
```

The valid request returns 201 with the book and Location header. Set title to an empty string, price to -10, or the ISBN to 9780134685992 to see individual validation errors. Try PATCH /api/v1/books/{id} with a body of `{"price":700}` to verify that the other fields are preserved.

The [SportX collection](postman/Sports_Tournament_API_Day30.postman_collection.json) uses port 8080. Start the backend with its normal database configuration. Set token to an Admin access token, verify sportId 1 exists, and run it on a practice database. It creates a temporary tournament and registers a uniquely named practice account before attempting duplicate registration. The repeated account request demonstrates 409. The negative-score request checks validation before the match can be changed.

## Sample responses

- [Successful creation](error-responses/success-response.json)
- [Field validation failure](error-responses/validation-error.json)
- [Invalid ISBN](error-responses/isbn-error.json)
- [Missing book](error-responses/not-found-error.json)
- [Unexpected server failure](error-responses/internal-server-error.json)

These are illustrative responses. IDs and timestamps depend on the current request.

## Common mistakes

If validation appears to do nothing, check the validation starter and @Valid on the request body. A 400 with malformed JSON means the request could not be parsed. If a PATCH fails with missing-field errors, use the optional update DTO. If a valid ISBN fails, recalculate its checksum and confirm the final digit. Use the actual resource ID from the creation response when checking GET or PATCH. Do not send the logged exception description or stack trace to a client.

The lab demonstrates how DTO validation, business rules, and global error handling work together to give clients clear HTTP responses.

## Verification

| Check | Result |
| --- | --- |
| Books Maven package | PASS |
| Books ISBN checksum, validation groups and sanitized 500 unit tests | 3 passed |
| Books collection requests over HTTP | 11 passed |
| Nested author book, XML response and media errors 415 and 406 | PASS |
| SportX regression suite on the H2 test profile | 44 passed |
| Additional SportX validation integration test (blank tournament/team names and negative match score) | 1 passed |

The Books collection request definitions were executed directly over HTTP. Both collection files were parsed as JSON. Postman desktop collection execution and a live SportX MySQL run were outside this verification.
