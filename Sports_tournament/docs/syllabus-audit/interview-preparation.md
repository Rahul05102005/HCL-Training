# SportX interview preparation

## A short project explanation

SportX is a sports tournament management capstone. A React and TypeScript single-page application calls a Spring Boot REST API. Spring services apply tournament rules, repositories persist data through JPA, and a relational database stores tournaments, teams, users and matches. The application is a modular monolith; a separate plain Java module demonstrates domain modeling and fixture/scoring logic. Redux Toolkit shares auth and tournament state, while React Hook Form and Zod validate user input.

## Walkthrough order

1. Start at `frontend/src/main.tsx`, then show route/page/component structure.
2. Follow one form into its Redux thunk and API client.
3. Follow the matching backend controller, DTO validation, service and repository/entity.
4. Explain the H2 development versus MySQL production profile.
5. Show role-based backend security and the JWT request flow.
6. Demonstrate a complete create/register/schedule/score workflow and explain its tests honestly.
7. Discuss known gaps: no frontend automated tests, Axios where Fetch is preferred, missing container pipeline, localStorage token risk, and config secrets that need externalization.

## Questions and concise answers

### Java and Spring Boot

**Why use services between controllers and repositories?** Controllers handle HTTP concerns; services hold business rules and transaction boundaries; repositories handle persistence. This keeps each responsibility focused.

**What does dependency injection provide?** Spring supplies required collaborators, reducing manual construction and making components replaceable and testable.

**Why validate on both frontend and backend?** Frontend validation gives fast feedback; backend validation is authoritative because clients can be bypassed.

**What is a transaction?** A group of database changes that commit together or roll back together, preserving consistency.

### JavaScript, TypeScript and React

**Why TypeScript?** It checks data shapes and component/API contracts during development, reducing runtime mistakes.

**What is a React effect for?** Synchronizing a component with external systems such as network requests or timers; cleanup releases those resources.

**When Redux versus Context?** Context is suitable for small shared values; Redux Toolkit provides structured updates and async workflows for multiple related app domains.

**What is a closure?** A function retaining access to variables from the scope where it was created; React callbacks must account for captured values.

### SQL and REST

**Why use foreign keys and indexes?** Foreign keys protect relationships; indexes speed common lookups but consume storage and add write cost.

**What makes REST stateless?** Each request carries enough context for the server to process it without relying on a prior request's in-memory session.

**What are common HTTP status codes?** 200 success, 201 created, 400 invalid request, 401 unauthenticated, 403 forbidden, 404 missing resource, and 500 unexpected server failure.

### JWT and security

**What is a JWT?** A signed token carrying claims. A signature detects tampering but does not encrypt its contents.

**Why enforce permissions on the server?** A user can bypass frontend controls and call API endpoints directly; server authorization protects the actual data.

**What must be improved before production?** Remove and rotate the checked-in JWT secret, require external DB credentials, review CORS and ownership rules, and reassess browser token storage.

### Docker and architecture

**What is a Docker image versus container?** An image is a packaged filesystem/configuration template; a container is a running instance.

**Why is SportX not split into microservices?** Its current scope benefits from simpler transactions and deployment; independent scaling/ownership needs do not justify distributed-system costs yet.

**How would you deploy it in cloud?** Host React as static assets behind a CDN, run the Spring service on managed container compute, use managed MySQL, and use secret management, TLS and centralized monitoring. This is a proposal, not an existing deployment.

## Agile and code review

Explain a story as a user need plus acceptance criteria. Estimate relative effort with story points, agree a Definition of Done, track work in a backlog, and use standups/retrospectives to surface blockers and improve delivery. A useful pull request describes intent, behavior, tests, risks and screenshots where relevant. Review correctness, security, readability and test evidence rather than author identity.

## Honesty in a walkthrough

Describe source evidence separately from executed results. The current audit did not run builds or tests. Do not claim automated frontend coverage, Docker support, production-grade security or cloud deployment until those exist and have been verified.
