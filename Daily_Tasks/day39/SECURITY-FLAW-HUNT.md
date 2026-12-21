# Security flaw hunt report

The seven findings below are intentionally isolated examples. They are not active SportX configuration.

| ID | Configuration | Security flaw | Why dangerous | Correction | Verification |
|---|---|---|---|---|---|
| F1 | URL | Broad `permitAll` | Any caller reaches protected APIs | Permit only auth/docs and require authentication elsewhere | `protectedRoutesAreNotPublic` |
| F2 | URL | Admin matcher after fallback | Admin rule is unreachable or weaker | Put role matchers before `anyRequest` | `adminRulePrecedesFallback` |
| F3 | JWT | Hardcoded weak secret | Repository readers can forge tokens | External Base64 secret and `Keys.hmacShaKeyFor` | `noSecretInExamples` |
| F4 | JWT | No expiry | Stolen access tokens remain valid | Five-minute expiry and parser validation | `accessTokensHaveLifetime` |
| F5 | JWT | Raw token logging | Logs become bearer credentials | Log safe metadata only | `noSensitiveLogging` |
| F6 | Ownership | Body `userId` trusted | IDOR lets one user select another owner | Use verified principal and service ownership check | `ownershipUsesPrincipal` |
| F7 | CORS | Wildcard with credentials | Any origin can make credentialed browser calls | Explicit configured origins | `corsIsExplicit` |

## Actual SportX review

`SecurityConfig` permits only authentication, health, documentation and explicitly public read-only routes. Mutating tournament, match and team routes have role matchers. `JwtTokenProvider` requires an external Base64 key, signs with HS256, adds `kind=access`, and sets the configured expiry. `JwtAuthenticationFilter` reloads current user authorities after verification and clears invalid authentication. `RefreshGrants` stores SHA-256 digests and consumes grants atomically. `SecurityEvaluator` checks tournament organizer, team manager and assigned referee ownership.

No additional production security change was required after review. The seven vulnerable examples remain isolated and are covered by executable tests.
