# Exception handling and HTTP status codes

## Error handling

`GlobalExceptionHandler` centralizes not-found, bad request, conflict, invalid credentials, access denial, validation/malformed input, persistence conflict, unsupported method/media type, and unexpected failure handling. Errors use Spring `ProblemDetail` with `application/problem+json`; SportX retains `message`, `timestamp`, and validation `details` extensions for the existing client. Unexpected exception text is logged, while clients receive a generic 500 detail. Security filter failures use the same format through `ApiSecurityErrorHandler`.

## Success statuses

- GET and successful updates: 200.
- Resource creation (registration, team, player, fixture, tournament): 201.
- Tournament deletion: 204.
- Validation: 400; authentication: 401; authorization: 403; missing resource: 404; conflict: 409; unacceptable representation: 406; unexpected failure: 500.

Tournament deletion is rejected while dependent records exist. Authentication and ownership checks remain enforced by Spring Security and method security.

## Verification

`AuthControllerTest` and `TournamentControllerTest` cover representative auth, validation, conflict, pagination, update/delete, and Problem Details responses. Full test results are summarized in `final-project-quality-audit.md`.
