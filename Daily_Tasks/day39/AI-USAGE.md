# AI-assisted security review

## Tool used

Codex was used as the available AI coding assistant. GitHub Copilot was not claimed or used.

## Prompt

“Review this Spring Security configuration and related JWT implementation for broad permitAll matchers, role ordering, CSRF, CORS, signing keys, expiration, token logging, filter ordering and ownership checks. Identify risks, recommend corrections and do not modify production code until findings are reviewed.”

## Suggestions and decisions

| No. | AI suggestion | Manually verified? | Decision | File changed | Test result |
|---|---|---|---|---|---|
| 1 | Check public matchers before the fallback | Yes | Accepted as review finding | `SecurityConfig.java` inspected | Existing SportX suite passed |
| 2 | Reject missing external JWT keys | Yes | Accepted as existing behavior | `JwtTokenProvider.java` inspected | Existing JWT tests passed |
| 3 | Require token type and expiry | Yes | Accepted as existing behavior | `JwtTokenProvider.java` inspected | Tamper/expiry tests passed |
| 4 | Reload current authorities after JWT verification | Yes | Accepted as existing behavior | `JwtAuthenticationFilter.java` inspected | Existing security tests passed |
| 5 | Add a wildcard CORS origin for convenience | Yes | Rejected as insecure | No production change | Explicit-origin configuration retained |
| 6 | Trust a body user ID for ownership | Yes | Rejected | No production change | `SecurityEvaluator` uses authenticated principal |

The review intentionally did not claim that Copilot generated any code. AI suggestions were checked against the actual source and tests before being recorded.

## Learning

Security code can compile while being dangerously permissive. A human reviewer must trace matcher ordering, token lifecycle, secret handling and ownership from the request boundary through the service layer.
