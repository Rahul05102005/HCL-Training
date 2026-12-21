# Day 38 final output

## Objective

Implement stateless JWT authentication with five-minute access tokens, opaque hashed refresh grants, refresh rotation, logout revocation and secure bearer-token filtering.

## Completed implementation

`JwtService` signs and verifies access tokens using the external `library.signing-key`. `AuthenticationService` validates the database user, issues a 300-second access token and an opaque refresh token, consumes refresh grants, and revokes them on logout. `RefreshGrants` stores only a SHA-256 digest and uses a conditional consume operation. `JwtFilter` reads `Authorization: Bearer`, validates signature and expiry, reloads current authorities and populates the `SecurityContext`. `SecurityConfig` places it before the username/password filter and reuses the stateless policy.

## Actual endpoints

- `POST /auth/login` returns `accessToken`, `refreshToken` and `expiresIn: 300`.
- `POST /auth/refresh` consumes the current refresh grant and issues a new pair.
- `POST /auth/logout` consumes the supplied grant and returns 204.
- `GET /books` accepts a valid access token and remains protected by role policy.

## Test evidence

`JwtFlowTest` and `JwtServiceTest` passed **2 tests, 0 failures, 0 errors**. The tests verified a valid bearer request, malformed token, tampered signature, expired access token, refresh success, logout, reuse of both consumed grants and use of an opaque refresh token as an access token. Access lifetime is exactly 300 seconds in `AuthenticationService`.

## Security notes

The key is supplied through `BOOKS_KEY` and is never committed. JWT payloads are signed and readable, not encrypted. Refresh values are random and their digests are persisted. Stateless sessions are configured with `SessionCreationPolicy.STATELESS`. The current Books sample has no mutable user-owned resource, so its ownership/IDOR surface is absent. SportX ownership checks remain in its existing security evaluator and team/tournament controllers.

## Run and collections

Set `BOOKS_ADMIN_PASSWORD` and a random base64 32-byte `BOOKS_KEY`, then run the existing Maven command in `README.md`. `Day38.postman_collection.json` and `SportX.postman_collection.json` are also copied under `postman/`. No real password or signing key is stored in either collection.

## Remaining issues

The automated tests use generated keys and H2. A production deployment still needs TLS, secret rotation policy, persistent MySQL verification and a dedicated concurrent ownership test for each mutable SportX resource.
