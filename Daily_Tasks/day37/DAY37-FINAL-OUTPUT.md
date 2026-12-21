# Day 37 final output

## Objective

Implement database-backed authentication and role-based authorization with Spring Security, BCrypt, method security and consistent 401/403 responses.

## Completed implementation

The executable Books module contains `LibraryUser`, `UserRepository`, `RegistrationService`, `LibraryUsers`, `AccessPolicy`, `AccountController`, `Application` and `SecurityConfig`. The catalog is reused as the existing Books API. Passwords are stored in `password_hash` and are encoded before persistence. `AccessPolicy` uses stateless sessions, public `/auth/**`, authenticated `GET /books/**` and `ADMIN` for book mutations.

## Actual security examples

`@PreAuthorize("hasRole('ADMIN')")` protects `GET /admin/accounts/count`. The URL rules allow a USER to read books but require ADMIN for other book methods. The custom entry point handles 401 and the access-denied handler handles 403 without stack traces.

## Test evidence

`AuthorizationTest` passed **1 test, 0 failures, 0 errors**. It verified BCrypt with `PasswordEncoder.matches`, public registration, USER read access, USER denial of the admin endpoint and ADMIN success. The first test attempt was blocked by a missing local `library-catalog` snapshot. Installing the existing catalog module and retrying resolved the environment dependency.

## Files and configuration

The module requires Java 21, Maven, H2 for the isolated test profile and `BOOKS_ADMIN_PASSWORD` for the seeded admin. The signing key is not part of Day 37. The existing `Day37.postman_collection.json` covers registration, login, USER and ADMIN requests. It remains at the existing location and is also available under `postman/`.

## Remaining issues

This exercise uses HTTP Basic for its deliberately small Books demonstration. JWT bearer authentication, refresh-token rotation and revocation are implemented and tested separately in Day 38. The Books sample does not include an ownership-based resource, so an IDOR test belongs to the SportX integration rather than this catalog exercise.
