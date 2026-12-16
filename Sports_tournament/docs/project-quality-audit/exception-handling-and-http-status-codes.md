# SportX Exception Handling and HTTP Status Codes

## Global Exception Handling (`@RestControllerAdvice`)

`GlobalExceptionHandler` (`backend/src/main/java/com/sportx/backend/exception/GlobalExceptionHandler.java`) and `ApiSecurityErrorHandler` (`backend/src/main/java/com/sportx/backend/security/ApiSecurityErrorHandler.java`) map all errors into **RFC 9457 `ProblemDetail`** (`application/problem+json`) payloads with compatible `message`, `timestamp`, and field-level `details` properties, without exposing stack traces or SQL internals:

- `ResourceNotFoundException` -> `404 Not Found`
- `BadRequestException` / `MethodArgumentNotValidException` / malformed JSON / constraint violations -> `400 Bad Request`
- `BadCredentialsException` / unauthenticated filter error -> `401 Unauthorized`
- `AccessDeniedException` / insufficient role or ownership -> `403 Forbidden`
- `ConflictException` / `FixtureConflictException` / `DataIntegrityViolationException` -> `409 Conflict`
- `HttpRequestMethodNotSupportedException` -> `405 Method Not Allowed`
- `HttpMediaTypeNotAcceptableException` -> `406 Not Acceptable`
- Unhandled `Exception` -> `500 Internal Server Error` (logged server-side with generic client message)

## Verified HTTP Status Codes

| Operation | Status Code | Verified Example |
|---|---|---|
| Read lists/resources | `200 OK` | `GET /api/v1/tournaments`, `/matches`, `/standings/tournament/1` |
| Create resource | `201 Created` | `POST /api/v1/auth/register`, `/teams`, `/teams/{id}/players`, `/fixtures`, `/tournaments` |
| Partial/full update | `200 OK` | `PATCH /api/v1/tournaments/{id}` |
| Delete empty tournament | `204 No Content` | `DELETE /api/v1/tournaments/{id}` |
| Validation / invalid query | `400 Bad Request` | Invalid `jerseyNumber: 0`, `page=-1`, invalid `status` |
| Invalid credentials / missing JWT | `401 Unauthorized` | Bad password or unauthenticated `GET /api/v1/auth/me` |
| Wrong role / non-owner | `403 Forbidden` | `ROLE_PLAYER` calling `POST /api/v1/tournaments` |
| Missing entity | `404 Not Found` | `GET /api/v1/tournaments/99999` |
| Duplicate / clash / non-empty delete | `409 Conflict` | Duplicate username, referee clash, non-empty tournament delete |
