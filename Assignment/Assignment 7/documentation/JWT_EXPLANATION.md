# JWT explained simply

## What is a JWT?

A JSON Web Token is a compact string of signed claims that a client presents on later requests. Here it is an access token. It identifies the username and includes a role claim for explanation; the API reloads the current authorities from the database before authorization.

## Header, payload, and signature

The compact form has three Base64URL-encoded sections separated by dots: `header.payload.signature`.

- The **header** says the token type and signing algorithm (HS256 here).
- The **payload** contains claims such as `sub` (username), role, `iat` (issued time), and `exp` (expiry). Encoding is not encryption. Anyone holding a token can decode it, so never put passwords or secret data in the payload.
- The **signature** is computed from the encoded header and payload using the server key. It detects changes to those sections.

## Generation and validation

1. Login asks Spring Security's `AuthenticationManager` to check the submitted credentials.
2. The DAO provider loads the BCrypt password hash and compares the submitted password through `PasswordEncoder`.
3. After success, the app signs username, role, issue time, and a 15-minute expiry using HS256.
4. The client sends `Authorization: Bearer <token>` to protected routes.
5. The JWT filter parses the signed token with the server key. A modified payload or wrong key fails signature checking. JJWT rejects an expired `exp`. The filter then reloads the user and current authorities.

Missing, malformed, invalid-signature, or expired tokens receive 401. A valid authenticated user with the wrong role receives 403.

## Protect the signing key

Anyone with an HMAC signing key can mint tokens that look valid. The repository contains a development-only fallback for the local class exercise. Use a private, random, Base64-encoded key from an environment variable or secret store in shared environments. Do not commit a real secret. Production systems also need a documented key rotation plan.

## Access and refresh tokens

| Access token | Refresh token |
|---|---|
| Sent to APIs to authorize requests | Sent only to a token endpoint to ask for another access token |
| Short lifetime (15 minutes here) | Usually longer lived and more sensitive |
| Implemented by this assignment | Not implemented here |

This app intentionally issues no refresh tokens. If added, store a cryptographic hash server-side, bind it to the user/session, rotate it on every use, detect reuse, and support revocation/logout. For browser clients, a protected HttpOnly, Secure, appropriately SameSite cookie can reduce script access; cookie authentication also needs CSRF defenses. Do not store a raw refresh token in a database or browser local storage. A stolen refresh token could otherwise keep minting access tokens. Rotation and revocation limit that window. Access and refresh tokens require separate validation rules and endpoints.
