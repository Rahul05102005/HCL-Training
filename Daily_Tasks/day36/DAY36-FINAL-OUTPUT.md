# Day 36 final output

## Objective

Review Sprint 3 and prepare an evidence-based Swagger demonstration for the existing SportX Tournament Management service.

## Actual implementation reviewed

Days 31–35 produced OpenAPI configuration, JPA repositories and relationships, DTO mapping, validation, pagination, transactions, AI review notes and a completed Tournament Management service. The source remains shared under `Sports_tournament/backend/src/main/java` through the existing Day 36 Maven source directory.

## Swagger and endpoints

The configured standalone URLs are `http://127.0.0.1:8036/swagger-ui.html` and `http://127.0.0.1:8036/v3/api-docs`. The collection exercises OpenAPI, login, create, list, patch, read, delete, missing-resource and logout operations. Controller routes also include PUT, fixture generation and tournament pulse. Responses use the existing `ApiResponse` DTO and RFC problem responses.

Create request:

```json
{"name":"Sprint Cup","sportId":1,"format":"ROUND_ROBIN","startDate":"2035-06-01","endDate":"2035-06-05","minTeams":4,"maxTeams":8}
```

The verified MockMvc test expects `201` on create, `200` on patch and read, `204` on delete, `404` after deletion, and `400` for an empty create payload.

## Verification

`mvn -o -s Sports_tournament/backend/.m2/settings-sportx.xml -f Daily_Tasks/day36/pom.xml test` completed with **1 test, 0 failures, 0 errors, 0 skipped**. Packaging also completed successfully and produced `target/day36-run.jar`. The initial Maven attempt hit a compiler resource error while reading a cached dependency; a retry succeeded.

The isolated H2 test profile verified persistence through create, patch, read and delete. Production MySQL was not exercised during this run. The previous local live-process capture could not be completed because the output paths were not created before process startup, so no live HTTP status is claimed here beyond the executed MockMvc evidence.

## Interview answers

DTOs keep JPA entities and lazy relationships behind a stable API boundary. The controller accepts request DTOs and returns `TournamentResponseDto`. Fixture generation is a service transaction because fixtures, matches and tournament status must commit or roll back together.

## Retrospective and Sprint 4

The retrospective and backlog are in `SPRINT-RETROSPECTIVE.md` and `SPRINT-4-BACKLOG.md`. Sprint 4 priorities are BCrypt and UserDetailsService, JWT and refresh-token security, role and ownership tests, and CI verification of protected APIs.

## Files

Updated `README.md`, `DEMO-GUIDE.md` and the existing collection and review notes. Added `SWAGGER-DEMO.md`, `SPRINT-RETROSPECTIVE.md`, `SPRINT-4-BACKLOG.md` and this final output. No application architecture or unrelated Day 31–35 source was replaced.

## Final status

Sprint 3 review documentation is complete, the existing Service 1 test passes, and the Swagger demo script is ready. MySQL restart verification and the exact Sprint 4 acceptance results remain future work.
