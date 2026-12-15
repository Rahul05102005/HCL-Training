# Validation and error handling

## Request validation

Write controllers call Bean Validation with `@Valid` before handing request DTOs to services. Current checks include:

- Registration: required username, email, password, and full name; username length; valid email; minimum password length; bounded phone/name values.
- Tournament: required sport, format, and dates; positive sport ID; dates not in the past; bounded name/description; team counts between 2 and 256. The service checks end date is not before start and minimum teams do not exceed maximum teams.
- Team/player: required names and tournament ID, positive IDs, bounded names/URLs, nonnegative jersey number, and valid optional player email.
- Fixture: positive referenced IDs, required scheduled time, time not in the past, and bounded round name.
- Score update: required team and event type, positive IDs, nonnegative minute, bounded notes.
- Final result: required nonnegative home/away scores and bounded notes.

Rules that depend on stored data or relationships (for example, whether two teams belong to the same tournament) remain in service logic. Controllers stay focused on transport.

## Central exception handling

`exception/GlobalExceptionHandler.java` maps application exceptions consistently:

| Condition | Status |
|---|---:|
| Validation, malformed JSON, invalid query/path type, business bad request | 400 |
| Bad credentials | 401 |
| Access denied | 403 |
| Resource not found | 404 |
| Duplicate or scheduling conflict | 409 |
| Unexpected exception | 500 |
| Missing or invalid authentication | 401 |
| Authenticated caller lacks permission | 403 |

The existing error contract is retained:

```json
{
  "timestamp": "2026-12-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed for one or more fields",
  "path": "/api/v1/tournaments",
  "details": ["name: Tournament name is required"]
}
```

For malformed input the response uses a generic client-safe message. Unexpected server exceptions are logged and return a generic 500 message. Do not add exception messages, SQL statements, passwords, token contents, or stack traces to those responses.

## Problem Details compatibility

Spring Framework 6 supports RFC Problem Details. SportX currently keeps its established `ApiErrorResponse` because the frontend displays `message` and some flows inspect `details`. The fields serve similar purposes to RFC 9457 `status`, `title`, `detail`, and `instance`, but the API does not currently return `application/problem+json`. A future migration should update and test the frontend and API clients together.
