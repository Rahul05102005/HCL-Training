# Assignment 7 — Spring Security and JWT

A beginner-friendly Java 21 REST API demonstrating username/password login, JWT access tokens, and role-based authorization for `ADMIN` and `STUDENT`.

## Technologies

Java 21, Spring Boot 3.3.4, Spring Security 6, Spring Web, Spring Data JPA, H2, JJWT, Maven, springdoc OpenAPI, MockMvc, and Postman.

## Run locally

From the workspace root in PowerShell:

```powershell
Set-Location "Assignment\Assignment 7"
mvn spring-boot:run
```

The key in `application.properties` is a development-only fallback. Set `JWT_SECRET` to a private Base64 key with at least 32 random bytes before exposing the app beyond a local demo. Generate a key with `openssl rand -base64 32`; do not commit it. Tokens expire after 15 minutes. Refresh-token handling is not implemented.

Swagger UI: <http://localhost:8080/swagger-ui.html>  
OpenAPI JSON: <http://localhost:8080/v3/api-docs>

## Dummy demo accounts

| Role | Username | Password |
|---|---|---|
| ADMIN | `admin.demo` | `Admin@123` |
| STUDENT | `student.demo` | `Student@123` |

Passwords are encoded with BCrypt. Registration always creates a STUDENT; callers cannot choose the ADMIN role.

## Routes

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/public/hello` | Public |
| POST | `/api/auth/register` | Public; creates STUDENT |
| POST | `/api/auth/login` | Public; returns a Bearer access token |
| GET | `/api/student/dashboard` | STUDENT |
| GET | `/api/admin/dashboard` | ADMIN |

Send `Authorization: Bearer <accessToken>` to protected endpoints. Missing, malformed, invalid-signature, and expired tokens return 401. A valid signed-in user with the wrong role gets 403.

## How authentication works

The login service sends credentials to Spring Security's `AuthenticationManager`. Its DAO provider loads the user and compares the submitted password with the stored BCrypt hash. After success, `JwtService` signs the username, role, issue time, and expiry using HS256. `JwtAuthenticationFilter` reads each Bearer token, verifies signature and expiry, reloads the user, and puts the authenticated principal and authorities in the request's `SecurityContext`. `SecurityFilterChain` applies URL rules. Sessions are stateless, and CSRF is disabled because this API authenticates with an Authorization header rather than a browser session cookie.

CORS is limited by default to local frontend ports 3000 and 5173. Set `CORS_ALLOWED_ORIGINS` to specific trusted origins in another environment. Credentialed CORS is disabled.

## Project structure

```text
src/main/java/com/hcl/assignment7/
  config/       SecurityFilterChain, authentication, CORS
  controller/   Auth, public hello, and role-protected dashboards
  dto/          Validated requests and response records
  entity/       JPA user with password hash and role
  exception/    JSON errors for validation and registration
  repository/   User persistence
  security/     JWT service, filter, and UserDetailsService
  service/      Registration and login logic
src/test/       MockMvc integration tests
documentation/  JWT explanation, flow, test guide, security review
postman/        Importable Postman collection
screenshots/    Put verified Swagger or Postman screenshots here
```

## Test

```powershell
mvn clean verify
```

The MockMvc integration tests cover public access, both logins and role dashboards, student denial at the admin endpoint, missing/invalid/expired tokens, registration hashing, and invalid registration. Import `postman/Assignment-7-Security-JWT.postman_collection.json` to try the endpoints manually. See [API testing](documentation/API_TESTING.md) for expected results and recorded verification.

## Explain it in a review

- `PasswordEncoder` stores a BCrypt hash; the original password is not saved.
- `AuthenticationManager` validates login credentials.
- A JWT is signed, not encrypted. Never place secrets in the payload.
- The filter verifies signature and expiry before setting authentication.
- `SecurityFilterChain` maps admin routes to ADMIN and student routes to STUDENT.
- There is no refresh-token endpoint. See [JWT explanation](documentation/JWT_EXPLANATION.md) for safe design notes.

## Scope

This is an educational local demo, not a production identity service. It does not include refresh-token support, account recovery, rate limiting, an audit trail, TLS termination, or signing-key rotation infrastructure. Demo passwords and the fallback key are local-only examples and must be replaced in a shared deployment.
