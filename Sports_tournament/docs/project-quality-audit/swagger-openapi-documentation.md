# SportX Swagger / OpenAPI Documentation

## Configuration

- **Dependency:** `springdoc-openapi-starter-webmvc-ui:2.5.0` (compatible with Spring Boot `3.3.4`).
- **Config Class:** `backend/src/main/java/com/sportx/backend/config/OpenApiConfig.java`
  - Defines API title, description, version (`1.0.0`), contact, and license.
  - Configures JWT HTTP Bearer security scheme (`Bearer Authentication`) and applies security requirements to protected operations.
  - Registers the RFC 9457 `ProblemDetail` schema and attaches standard `400`, `401`, `403`, `404`, `406`, `409`, `500`, `201`, and `204` responses via `OperationCustomizer`.
  - Documents pagination headers (`X-Total-Elements`, `X-Page`, `X-Page-Size`, `X-Total-Pages`, `X-Has-Next`, `X-Has-Previous`) on paginated endpoints.
- **DTO & Controller Annotations:** Request and response DTOs include `@Schema` descriptions and examples; controllers document `@Tag`, `@Operation`, and `@Parameter` query options (`status`, `search`, `page`, `size`, `sort`, `direction`).

## Verification

- Automated tests verify `GET /v3/api-docs` returns OpenAPI 3 JSON with registered routes, `ProblemDetail` error codes, pagination parameters, and DTO schemas (`PlayerCreateRequest`, `TournamentCreateRequest`, `StandingResponseDto`).
- Live verification against the running backend confirmed HTTP `200` on `http://127.0.0.1:8080/v3/api-docs` and `http://127.0.0.1:8080/swagger-ui/index.html`.
