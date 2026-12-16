# Architecture and data flow

## Shape of the system

SportX is a modular monolith. The browser UI is a separate React single-page application. One Spring Boot application owns the REST API, domain/application services, persistence and authentication. `core-java/` is a separate Maven module for plain Java sports domain and fixture/scoring concepts; the backend POM declares it as a dependency. A relational schema and SQL learning exercises live under `database/`.

The backend is not microservices-based: no service discovery, API gateway, distributed tracing or inter-service calls were found. This keeps transactions and local development straightforward for the present capstone scale.

## Request path

1. `frontend/src/main.tsx` mounts React under Redux Provider and BrowserRouter.
2. `frontend/src/pages/` and `components/` collect user input and render views. Forms in login/registration/team/tournament flows use React Hook Form and Zod.
3. `frontend/src/store/` thunks call `frontend/src/api/client.ts`. The current client uses Axios and adds a bearer access token from localStorage. Vite proxies `/api` to `http://localhost:8080` during development.
4. Spring MVC controllers under `backend/src/main/java/com/sportx/backend/controller/` receive `/api/v1` requests, map DTOs and delegate to service classes.
5. Services enforce business behavior and use Spring Data repositories and JPA entities to read/write the configured database. Bean Validation and the global exception layer provide validation/error responses.
6. The API serializes a response as JSON; Redux or local component state updates the view, with loading and error indicators where implemented.

## Main data concepts

Backend entities include tournament, team, match, user and venue concepts; DTO packages group auth, team, match, sport, standing and common API payloads. Repositories provide persistence access. `core-java/src/main/java/com/sportx/core/domain/` separately models sports, people, teams, fixtures, matches, standings and tournaments. `database/schema.sql`, `seed.sql`, `queries.sql`, `indexes.sql`, `transactions.sql` and `view.sql` provide relational learning examples.

## Authentication path

The auth Redux slice submits login/registration, stores access and refresh tokens plus user data in browser localStorage, and marks auth state. The API client attaches the access token and attempts refresh after a 401. Backend JWT filter/security configuration validates API requests and role/ownership rules. Browser localStorage is accessible to injected script, so production should prefer secure, HttpOnly, SameSite cookies or a carefully assessed short-lived access-token design with XSS controls. Route guards are not evident in the frontend and must not substitute for backend authorization.

## Configuration and boundaries

Development uses an H2 in-memory database profile; production profile targets MySQL through environment-overridable settings. The source currently includes a fixed JWT signing secret in base config and a production DB password fallback; see `security-review.md`. Vite proxy is development-only. OpenAPI dependency and endpoint settings exist, but a live spec was not fetched in this verification pass.

## Where to add features

Keep HTTP mapping in controllers, rules in services/domain, persistence in repositories, transport types in DTOs, and UI state/API calls in existing Redux and API modules. Avoid splitting services until independent deployment, scaling or ownership needs justify the extra operational cost.
