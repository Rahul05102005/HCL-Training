# Day 35 | Tournament Management self-review

No partner repository was provided. This review covers the shared SportX service and the existing Day 35 harness.

## Concept Mandate rows 5 and 6

The training workbook PROJECT LIST & RUBRICS.xlsx identifies JFS-45 in Project Catalog row 48. Master Daily Plan row 36 requests Concept Mandate rows 5 and 6 but does not include their text. The repository, accessible training workbook and curriculum did not supply those two requirements. Both rows remain **unverified**. Mandatory NFR rows and the assignment checklist are separate sources. Exact compliance requires the original two rows.

## Checklist and evidence

| Area | Check performed | Result |
|---|---|---|
| Controller | Compare live methods, paths, status codes and DTOs with the OpenAPI document. | Eight operations found. |
| Service | Inspect constructor injection and ownership of domain rules. | Dates, format and enrollment rules stay in the service. |
| Repository | Exercise combined filters and inspect query parameters. | Search and status both apply. |
| Validation | Submit empty input, reversed dates and contradictory team counts. | 400 in each case. |
| Transactions | Fail after both schedule inserts and retry. | Counts restored, retry succeeded. |
| Swagger | Follow UI redirect and load its configured specification. | HTTP 200 and expected success schemas. |
| Exceptions | Request an unknown sport and delete a populated tournament. | 404 and 409 respectively. |
| Testing | Run both Maven suites and the edited collection. | 61 Maven tests and 20 Newman assertions passed. |
| Architecture | Inspect the Maven source directory and daily tree. | One shared implementation. |
| Database | Compare entity relationships with Flyway and exercise H2 JPA. | No migration edits. Production MySQL was not exercised. |

## Findings and corrections

| Severity | Original issue | Resolution | Changed file |
|---|---|---|---|
| High | A second generator could check for fixtures before the first request finished. | Lock the tournament before the existing eligibility and duplicate checks. Update the repository stubs. | FixtureGenerationService.java, FixtureGenerationServiceTest.java |
| High | PUT and PATCH could reduce capacity below enrollment. | Lock the same row used during team registration and compare capacity with the registered count. Reject violations with 409. | TournamentService.java |
| Medium | Search silently bypassed status. Unknown status values returned an empty page. | Validate against the four schema states, combine both filters in JPQL and order ties by ID. | TournamentService.java, TournamentRepository.java |
| Medium | Create duplicated validation and handled outer whitespace differently. | Reuse the format and range checks and strip names on create and replacement. | TournamentService.java |
| Medium | Fixture documentation described only round robin and did not specify duplicate generation. | Add method response annotations, path descriptions and a fixture conflict response. | TournamentController.java |
| High | A failing schedule after inserts had no daily rollback test. | Verify row counts during the failure and after rollback, retry and check duplicate rejection. | TournamentManagementTest.java |
| Medium | Newman rejected a redeclared data variable, so the token and tournament ID were unavailable. PUT and pulse were missing. | Rename the script variable and exercise replacement, pulse and invalid operations. | Day35.postman_collection.json |

## Final assessment

The implementation findings above are resolved. The test exercises sequential duplicate rejection and transaction rollback. It does not simulate concurrent MySQL clients. Formal mandate sign-off remains open pending source text. See the [run report](DAY35-FINAL-OUTPUT.md).
