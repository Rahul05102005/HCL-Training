# Retrospective

Existing DTOs and JPA graphs reduced rework. The local MySQL user lacked schema creation rights. Separating test schemas protects development data. The documentation review showed why an HTTP status override must retain the response schema.

## Sprint 4 backlog

- Measure page latency with a larger dataset and verify query plans.
- Add CI with isolated MySQL and collection runs.
- Review self-registration policy and session cleanup with the product owner.
- Exercise concurrent score submissions and refreshes across browser tabs.
