# OpenAPI and Swagger

Springdoc OpenAPI is included through `springdoc-openapi-starter-webmvc-ui` in `backend/pom.xml`. `config/OpenApiConfig.java` provides SportX title, description, version, contact, and an HTTP bearer JWT scheme. Controllers have tags and operation descriptions; Springdoc derives schemas from request and response DTOs.

When the backend is running:

- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Swagger endpoints are public in `SecurityConfig`. For protected routes, click **Authorize**, enter `Bearer <access-token>` (or the token depending on the UI prompt), then try the operation. Login and registration return tokens using the normal `ApiResponse` envelope.

The docs are generated from existing routes; there are no mock endpoints. The OpenAPI customizer adds per-operation bearer requirements, common 400/401/403/404/406/409/500 Problem Details responses, creation/deletion status codes, and pagination headers. `ProblemDetail` includes the compatibility extensions. Request DTO schemas and query parameters are derived from controller signatures.
