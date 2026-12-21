# Swagger demo guide

## Service

The demonstrated Service 1 is Tournament Management in SportX. Organizers create and maintain tournaments, team managers register teams, and viewers can read tournament summaries. The standalone Day 36 profile uses `http://127.0.0.1:8036/swagger-ui.html` and `http://127.0.0.1:8036/v3/api-docs`.

## Five-minute script

1. Introduce the tournament resource and authorize with `POST /api/v1/auth/login`.
2. Show the Tournament tag and its DTO-backed operations. Create with `POST /api/v1/tournaments` and point out `201 Created` and the `Location` header.
3. List with `GET /api/v1/tournaments?page=0&size=1&sort=name`, read an ID, then use `PATCH /api/v1/tournaments/{id}`.
4. Explain `TournamentEntity`, `TournamentRepository`, `TournamentService`, JPA relationships and `@Transactional` fixture generation.
5. Submit `{}` to create and show `400`. Delete the new empty tournament with `DELETE`, then show the subsequent `404`.

## Request examples

```json
{"name":"Review Cup","sportId":1,"format":"ROUND_ROBIN","startDate":"2035-06-01","endDate":"2035-06-07","minTeams":4,"maxTeams":8}
```

The checked Postman flow records `200` OpenAPI, `200` login, `400` invalid input, `201` create, `200` list, `200` patch, `200` read, `204` delete, `404` missing resource and `204` logout. See `Day36.postman_collection.json` and the Maven test for executable examples.

## Reviewer questions

**Why are DTOs used instead of returning `TournamentEntity`?** DTOs define the public contract and prevent lazy JPA relationships or internal organizer fields from being serialized. `TournamentResponseDto` and `TournamentController` show this boundary.

**What does the transaction protect?** Fixture generation writes fixtures, matches and tournament status together. `FixtureGenerationService.generate` is transactional, so a failed write rolls the complete operation back.

## Files to show

`TournamentController.java`, `TournamentService.java`, `TournamentRepository.java`, `TournamentEntity.java`, `GlobalExceptionHandler.java`, `OpenApiConfig.java`, and `SprintDemoTest.java`.
