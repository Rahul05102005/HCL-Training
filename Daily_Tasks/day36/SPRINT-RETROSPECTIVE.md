# Sprint 3 retrospective

## What went well

- API documentation is generated from the actual controller and DTO annotations.
- Tournament lifecycle tests cover login, validation, creation, patch, read, delete and missing-resource handling.
- JPA paging, entity graphs, DTO mapping and transactional fixture generation are exercised by the existing SportX tests.

## What needs improvement

- MySQL restart and collection checks should run in CI instead of only in a local profile.
- Listing performance needs a production-sized dataset and query-plan evidence.
- Security scenarios need broader tests for refresh-token expiry and simultaneous score updates.

## Action items

| Problem | Sprint 4 solution | Priority |
|---|---|---|
| MySQL verification is manual | Add an isolated MySQL service and Postman job to CI | High |
| Scale evidence is missing | Seed 10,000 tournaments and record p95 latency and query plans | Medium |
| Refresh and scoring races need coverage | Add concurrent integration tests and stale-write conflict assertions | High |
