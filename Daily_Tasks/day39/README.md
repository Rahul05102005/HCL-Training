# Day 39 | AI Integration (Security): Security Flaw Hunt

This exercise reviews seven intentionally vulnerable snippets in isolation and compares them with the existing SportX security implementation. The vulnerable snippets are data in `FlawHuntExamples`, not Spring beans, so they cannot become active application configuration.

## Run

```powershell
mvn -f Daily_Tasks/day39/pom.xml test
```

The report is in [SECURITY-FLAW-HUNT.md](SECURITY-FLAW-HUNT.md), AI review notes are in [AI-USAGE.md](AI-USAGE.md), and the evidence summary is in [DAY39-FINAL-OUTPUT.md](DAY39-FINAL-OUTPUT.md).

## Review flow

Client request → SecurityFilterChain → authentication → authorization → controller → service ownership check → repository. Review public matchers before the authenticated fallback. For JWT, verify an external strong key, algorithm, type and expiry before creating an authentication. For mutations, derive identity from the verified principal rather than a request body ID.

SportX already uses BCrypt, stateless sessions, an explicit CORS origin list, an HS256 key from `sportx.jwt.secret`, five-minute access tokens, `kind=access`, hashed refresh grants and ownership checks in `SecurityEvaluator`.
