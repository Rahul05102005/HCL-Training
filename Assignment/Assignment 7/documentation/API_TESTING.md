# API testing guide

## Dummy accounts

`admin.demo` / `Admin@123` and `student.demo` / `Student@123` are demo accounts seeded with BCrypt hashes at startup.

## Automated scenarios

Run `mvn clean verify` from the Assignment 7 folder. `SecurityApiIntegrationTest` uses Spring Boot, H2, Spring Security Test, and MockMvc to exercise routes and tokens.

| Scenario | Request | Expected status |
|---|---|---:|
| Public hello without token | `GET /api/public/hello` | 200 |
| Login ADMIN | `POST /api/auth/login` with admin demo credentials | 200 + Bearer access token |
| ADMIN dashboard | `GET /api/admin/dashboard` with ADMIN token | 200 |
| Login STUDENT | `POST /api/auth/login` with student demo credentials | 200 + Bearer access token |
| STUDENT dashboard | `GET /api/student/dashboard` with STUDENT token | 200 |
| STUDENT on admin dashboard | `GET /api/admin/dashboard` with STUDENT token | 403 |
| Protected route, no token | `GET /api/student/dashboard` | 401 |
| Invalid token | Protected route with `Bearer not.a.valid.jwt` | 401 |
| Expired token | Protected route with signed token whose expiry is in the past | 401 |
| Invalid registration fields | `POST /api/auth/register` short username/password | 400 |
| Valid registration | `POST /api/auth/register` valid username/password | 201, STUDENT role |

## Example requests

```http
GET http://localhost:8080/api/public/hello
```

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{"username":"admin.demo","password":"Admin@123"}
```

The login response has `accessToken`, `tokenType`, `expiresInSeconds`, `userId`, `username`, and `role`. Use the token in Postman's Bearer Token authorization field or send:

```http
GET http://localhost:8080/api/admin/dashboard
Authorization: Bearer <paste accessToken here>
```

```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{"username":"review.student","password":"Training@123"}
```

The registration request intentionally has no role field.

## Observed results

Automated and live HTTP checks were run on 2026-12-21:

- `mvn clean verify` completed with **BUILD SUCCESS**. Surefire reported **8 tests, 0 failures, 0 errors, 0 skipped**.
- The packaged application started on port 8080.
- Live HTTP returned 200 for public hello, both login calls, the ADMIN dashboard with an ADMIN token, the STUDENT dashboard with a STUDENT token, and OpenAPI JSON.
- A STUDENT token on the ADMIN dashboard returned 403. No token and an invalid token on the STUDENT dashboard returned 401.
- MockMvc also verified tampered-signature and expired-token rejection, invalid registration (400), and registration creating a BCrypt-hashed STUDENT account (201).
- A Postman collection is provided, but a Postman UI run and screenshots have not been performed or claimed.

See `../output/maven-verify-output.txt`, `../output/test-output.txt`, and `../output/http-smoke-test.txt` for captured evidence.
