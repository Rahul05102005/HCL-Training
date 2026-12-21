# Day 35 | Tournament Management results

## Scope and files

The existing Day 35 POM, tests and audit client identify Tournament Management as Service 1. The module compiles the original backend Java sources. All eight controller operations already existed. This work completed validation, persistence checks, transaction coverage and API documentation without adding routes or changing authentication.

New files are `CODE-REVIEW.md`, this report and [evidence/http.json](evidence/http.json). The existing README now includes layer responsibilities and execution steps. The remaining edited files and their fixes are listed below.

## Executed API checks

| Operation | OpenAPI summary | Observed status |
|---|---|---|
| `get /api/v1/tournaments/{id}` | Get Tournament Details | 200 and 404 |
| `put /api/v1/tournaments/{id}` | Replace Tournament | 200 |
| `delete /api/v1/tournaments/{id}` | Delete Empty Tournament | 204 and 409 |
| `patch /api/v1/tournaments/{id}` | Update Tournament Fields | 200, 400, 404 and 409 |
| `get /api/v1/tournaments` | List Tournaments | 200 |
| `post /api/v1/tournaments` | Create Tournament | 201 and 400 |
| `post /api/v1/tournaments/{id}/fixtures/generate` | Generate Fixtures | 200 and 409 in MockMvc, 400 over HTTP |
| `get /api/v1/tournaments/{id}/pulse` | Tournament Pulse | 200 |

The packaged JAR served Swagger UI at `http://127.0.0.1:8035/swagger-ui/index.html` with HTTP 200. The Swagger configuration pointed to `/v3/api-docs`. The verifier checked the UI HTML and parsed each operation and success code. The evidence includes the schema references and excludes login tokens.

## Real HTTP exchanges

The examples below use parsed response JSON from the local run. The replacement and partial update preceded the final GET. The 204 response had an empty body.

```http
POST /api/v1/tournaments
{"name":"Review Cup","sportId":1,"format":"ROUND_ROBIN","startDate":"2035-06-01","endDate":"2035-06-07","minTeams":4,"maxTeams":8}

HTTP 201
{
  "success": true,
  "message": "Tournament created successfully",
  "data": {
    "id": 3,
    "name": "Review Cup",
    "sportId": 1,
    "sportName": "Football",
    "organizerId": 1,
    "organizerName": "System Administrator",
    "format": "ROUND_ROBIN",
    "startDate": "2035-06-01",
    "endDate": "2035-06-07",
    "status": "UPCOMING",
    "minTeams": 4,
    "maxTeams": 8,
    "currentTeamsCount": 0,
    "description": null,
    "createdAt": "2026-12-21T15:54:07.8855524"
  },
  "timestamp": "2026-12-21T15:54:07.8965562"
}
```

```http
PATCH /api/v1/tournaments/3
{"minTeams":9}

HTTP 400
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Minimum team count cannot exceed maximum team count",
  "instance": "/api/v1/tournaments/3",
  "message": "Minimum team count cannot exceed maximum team count",
  "timestamp": "2026-12-21T15:54:08.429863"
}
```

```http
GET /api/v1/tournaments/3

HTTP 200
{
  "success": true,
  "message": "Tournament retrieved",
  "data": {
    "id": 3,
    "name": "Updated Cup",
    "sportId": 1,
    "sportName": "Football",
    "organizerId": 1,
    "organizerName": "System Administrator",
    "format": "ROUND_ROBIN",
    "startDate": "2035-06-01",
    "endDate": "2035-06-07",
    "status": "UPCOMING",
    "minTeams": 4,
    "maxTeams": 8,
    "currentTeamsCount": 0,
    "description": null,
    "createdAt": "2026-12-21T15:54:07.885552"
  },
  "timestamp": "2026-12-21T15:54:09.1475945"
}
```

```http
DELETE /api/v1/tournaments/3

HTTP 204
```

```http
GET /api/v1/tournaments/3

HTTP 404
{
  "type": "about:blank",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "Tournament not found: 3",
  "instance": "/api/v1/tournaments/3",
  "message": "Tournament not found: 3",
  "timestamp": "2026-12-21T15:54:09.419609500"
}
```

## Database and rollback

The existing Day 35 test profile connected to `jdbc:h2:mem:day35` in MySQL compatibility mode. The separate GET returned Updated Cup and the GET after deletion returned 404. A missing sport (999999) returned 404. Reversed dates, missing fields and fixture generation without teams returned 400.

`scheduleRollsBackThenRetries` created a three-team tournament. Reducing capacity to two returned 409 and the repository still returned the original name. A test spy then counted one additional fixture and one additional match inside the transaction before throwing. Outside that transaction both counts returned to baseline and status was UPCOMING. Retrying produced three fixtures and three matches and changed status to ONGOING. A duplicate request returned 409 without adding rows.

The production schema retains its sport and organizer foreign keys, team relationship and version column. No persistent MySQL instance was used for this isolated run. H2 results do not establish cross-restart durability or MySQL concurrency behavior.

## Execution evidence

| Run | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| Day 35 Maven package | 4 | 0 | 0 | 0 |
| SportX backend Maven test | 57 | 0 | 0 | 0 |

Newman completed 16 requests and 20 assertions with 0 failures on the corrected run. The [README](README.md) contains the commands. Maven writes per-test details under each module's `target/surefire-reports`.

## Review and learning

| Severity | Original issue | Resolution | Changed file |
|---|---|---|---|
| High | A second generator could check for fixtures before the first request finished. | Lock the tournament before the existing eligibility and duplicate checks. Update the repository stubs. | FixtureGenerationService.java, FixtureGenerationServiceTest.java |
| High | PUT and PATCH could reduce capacity below enrollment. | Lock the same row used during team registration and compare capacity with the registered count. Reject violations with 409. | TournamentService.java |
| Medium | Search silently bypassed status. Unknown status values returned an empty page. | Validate against the four schema states, combine both filters in JPQL and order ties by ID. | TournamentService.java, TournamentRepository.java |
| Medium | Create duplicated validation and handled outer whitespace differently. | Reuse the format and range checks and strip names on create and replacement. | TournamentService.java |
| Medium | Fixture documentation described only round robin and did not specify duplicate generation. | Add method response annotations, path descriptions and a fixture conflict response. | TournamentController.java |
| High | A failing schedule after inserts had no daily rollback test. | Verify row counts during the failure and after rollback, retry and check duplicate rejection. | TournamentManagementTest.java |
| Medium | Newman rejected a redeclared data variable, so the token and tournament ID were unavailable. PUT and pulse were missing. | Rename the script variable and exercise replacement, pulse and invalid operations. | Day35.postman_collection.json |

The training workbook PROJECT LIST & RUBRICS.xlsx identifies JFS-45 in Project Catalog row 48. Master Daily Plan row 36 requests Concept Mandate rows 5 and 6 but does not include their text. The repository, accessible training workbook and curriculum did not supply those two requirements. Both rows remain **unverified**. Mandatory NFR rows and the assignment checklist are separate sources. Exact compliance requires the original two rows.

The functional checks passed. The [self-review](CODE-REVIEW.md) records the outstanding assessment. A failed HTTP response alone cannot prove rollback. Reading the database inside and after the transaction shows whether the writes were actually undone.
