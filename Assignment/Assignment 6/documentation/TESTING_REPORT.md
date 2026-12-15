# Testing Report

## Test setup

Tests use JUnit 5 with Spring Boot's `@SpringBootTest` and `@AutoConfigureMockMvc`. MockMvc sends HTTP-style requests through the application without requiring a separate server process. The test profile uses the configured in-memory H2 database.

## Cases covered

| Test | Expected behavior |
| --- | --- |
| Get all students | `200 OK` and a JSON list |
| Get an existing student | `200 OK` and matching student details |
| Create student | `201 Created` with generated ID |
| Replace with PUT | `200 OK` with every editable field updated |
| Patch one field | `200 OK`; supplied field changes and other fields remain intact |
| Delete student | `204 No Content`, then GET returns 404 |
| Invalid request | `400 Bad Request` with field-level validation details |
| Unknown ID | `404 Not Found` with a useful message |
| OpenAPI document | `/v3/api-docs` returns OpenAPI 3 JSON containing student paths |

## Actual result

The Maven test command completed successfully on Java 21 with Spring Boot 3.3.4.

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
EXIT CODE: 0
```

The complete command output is saved in `../output/test-output.txt`. Maven's detailed Surefire report is generated in `target/surefire-reports/` whenever the tests are run.

## Packaged application smoke check

The packaged JAR was also started locally. Actual HTTP output is saved in `../output/http-smoke-test.txt`. The live check displayed all three seeded students, created and retrieved a record, replaced it with PUT, patched one field while preserving the other values, returned 400 for invalid data, returned 404 for an unknown ID, deleted the test record, and loaded the OpenAPI document. The delete request returned an empty body. Its HTTP 204 status was separately confirmed with curl and by the MockMvc delete test.

## Screenshots

No screenshots were captured. The automated request and response assertions, Maven test output, and saved live HTTP transcript are the test evidence for this submission.
