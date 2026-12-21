# Day 37 security implementation

## Authentication and authorization

The Books exercise uses a database-backed `LibraryUser` entity with `USER` and `ADMIN` roles. `RegistrationService` encodes every password with `BCryptPasswordEncoder`. `LibraryUsers` implements `UserDetailsService` and maps the stored role to Spring Security's `ROLE_*` authority.

`AccessPolicy` enables method security and configures a stateless filter chain. `GET /books/**` is authenticated. Mutating `/books/**` routes require `ROLE_ADMIN`. Registration, login, refresh and logout are public. `AccountController.count` demonstrates `@PreAuthorize("hasRole('ADMIN')")`.

The custom entry point and access-denied handler return JSON with a message and status 401 or 403. CSRF is disabled for this stateless API because credentials are sent explicitly in the Authorization header. A browser deployment still needs TLS and a deliberate CORS allowlist. No wildcard-with-credentials configuration is used by this exercise.

## Evidence

`AuthorizationTest` verified an unauthenticated 401, registration, a non-plaintext BCrypt hash, USER access to `GET /books`, USER denial at the admin endpoint with 403, and ADMIN access with 200. The test suite passed 1 test with no failures.

## Limitation

This isolated Day 37 exercise intentionally demonstrates HTTP Basic against the Books API. The SportX application uses the separate JWT implementation documented for Day 38. The Books exercise has no user-owned resource, so IDOR ownership is not applicable to its endpoints.
