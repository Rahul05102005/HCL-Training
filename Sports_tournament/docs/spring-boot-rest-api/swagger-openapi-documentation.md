# Swagger and OpenAPI

Springdoc OpenAPI 3 matches the existing Spring Boot version. `OpenApiConfig` defines the SportX API metadata, JWT bearer scheme, Problem Details schema, and an operation customizer for protected-route security, common error responses, create/delete statuses, and pagination headers. Controller annotations and request/response DTOs supply operation descriptions, parameters, and schemas.

When the backend is running, OpenAPI JSON is at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`. Swagger routes are permitted by the security configuration; protected endpoints can be authorized with a JWT.

`TournamentControllerTest` requests and inspects generated OpenAPI JSON, including pagination and error responses. A live browser check is pending a working MySQL account because the backend cannot currently start against the local database.
