# Security review

This is a source/configuration review, not a penetration test or complete OWASP assessment.

## Positive controls found

- Spring Security and JWT dependencies plus security filter/configuration and JWT classes exist under `backend/src/main/java/com/sportx/backend/security/` and `config/`.
- Authentication DTO/service/controller classes exist.
- Password encoder and role/ownership patterns appear intended; verify their exact behavior with focused tests.
- Backend DTO validation and a global exception handler exist.
- Spring Data/JPA repositories are used, which normally bind query parameters safely.
- React text rendering escapes interpolated text by default; no claim is made for unsafe HTML sinks without a full component audit.

## High-priority findings

1. **Fixed for current config:** the shared JWT signing secret was removed from `application.yml`. Development now has a separate explicitly development-only key, while production requires `SPORTX_JWT_SECRET`. The previous committed key must still be treated as compromised and rotated anywhere it was used; inspect repository history as part of credential response.
2. **Fixed for current config:** `application-prod.yml` now requires `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` rather than defaulting to a known credential.
3. **Fixed for current config:** `SecurityConfig` no longer allows every origin with credentials. Origins are configured with `SPORTX_CORS_ALLOWED_ORIGINS`; the default permits only the local Vite origin. Set the exact deployed frontend origin(s) in production.
4. `frontend/src/store/authSlice.ts` stores access and refresh tokens in localStorage, which makes them readable to any successful same-origin script injection. Prefer HttpOnly/Secure/SameSite cookie transport if the backend contract can support it, or document and mitigate XSS risks with CSP, output controls, dependency hygiene and short token lifetimes.
5. Frontend route protection is not evident. Treat this as UX only; enforce authorization on every backend endpoint and test role plus resource ownership boundaries.
6. `application-dev.yml` enables H2 console with `web-allow-others: true`. Keep the dev console isolated to local development and never expose it to an untrusted network.

## Review areas requiring verification

- Production CORS origins and allowed headers/methods; do not use wildcard origins with credentials.
- CSRF policy relative to bearer header versus cookie authentication.
- JWT algorithm/key length, expiration, refresh-token rotation/revocation, issuer/audience validation and replay behavior.
- Password hashing algorithm/work factor and registration/login rate limits.
- Ownership checks for tournament, team, match and score mutations; deny by default.
- DTO allowlists, size/range validation, safe error responses and log redaction.
- Query construction and any native SQL for injection; database account least privilege.
- Dependency vulnerability scanning and container image scanning when CI is introduced.

## OWASP-oriented status

Broken access control, cryptographic failures, injection, insecure design, security misconfiguration, vulnerable dependencies, authentication failures, integrity/logging/monitoring gaps and SSRF were not exhaustively tested. Source evidence is insufficient to mark these fully safe. No credentials or secret values are reproduced in this document.
