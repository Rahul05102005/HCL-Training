# DTO validation and dependency injection

## Request/response separation

Controllers accept dedicated request DTOs and return response DTOs inside `ApiResponse`; JPA entities are not controller return types. Create and partial-update tournament DTOs are separate. Authentication responses expose user summaries and tokens, not `UserEntity` or password hashes. `MatchResponseMapper` centralizes fixture, match, and score-event response mapping.

## Validation

DTOs use Jakarta Validation for required values, sizes, email formats, positive identifiers, date bounds, team limits, jersey numbers, scores, and partial-update nonempty requests. Service-level checks cover rules depending on stored relationships or multiple fields, including tournament date ordering, team-count ordering, fixture participation, referee role, and player/team ownership. Request size constraints now match the corresponding VARCHAR columns.

## Dependency injection

All Spring components use required constructor dependencies (`final` fields and `@RequiredArgsConstructor` where applicable). No field-injected `@Autowired` usage was found. Tournament fixture generation and dashboard aggregation were extracted to reduce service dependency counts.

## Files and verification

- DTOs: `backend/src/main/java/com/sportx/backend/dto/`
- Services: `backend/src/main/java/com/sportx/backend/service/`
- Controller validation tests: `backend/src/test/java/com/sportx/backend/`
- Backend suite: `mvn -s .m2/settings-sportx.xml test`.

Database validation remains the final guard for constraints that span rows or must survive non-API writes.
