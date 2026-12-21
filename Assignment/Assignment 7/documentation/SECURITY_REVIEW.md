# Security review exercise

The following configuration is intentionally insecure and is **not used by the working application**. It is an educational anti-pattern:

```java
// DO NOT USE. Educational anti-patterns only.
http.csrf(csrf -> csrf.disable())
    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

String storedPassword = request.password(); // plain text
String secret = "my-secret";                // hard-coded
String subject = token.split("\\.")[1];     // decode only; signature not checked
// no exp check, no role checks, implicit session behavior
// raw refresh token stored forever and never rotated
```

## Findings and corrections

| Weakness | What is wrong? | Risk | Correction |
|---|---|---|---|
| Every route uses `permitAll()` | Authentication is never required | Anyone could call admin operations | Permit only public/auth/docs routes; require authentication elsewhere |
| Payload is decoded without signature verification | Claims are trusted without checking who signed them | An attacker can edit username or role | Parse and verify using a protected signing key |
| No expiry is checked | Tokens can remain usable forever | A leaked token stays useful | Require a short `exp` and check it on every request |
| Plain passwords are stored | A database dump exposes credentials | Passwords may be reused against other services | Store BCrypt hashes and compare with `PasswordEncoder` |
| No role-based authorization | Login does not constrain which features a user may access | Students may reach administrator actions | Add least-privilege rules such as `hasRole("ADMIN")` |
| Signing secret is hard-coded | Source and binaries expose signing ability | Attackers can forge tokens | Inject a random key through an environment/secret store; rotate it safely |
| Session behavior is implicit | Server state may be retained accidentally | Confusing behavior and scaling | Explicitly configure `SessionCreationPolicy.STATELESS` |
| Refresh token stored raw and reused forever | A database leak exposes long-lived credentials | Stolen credentials keep minting access tokens | Store a hash, rotate on use, detect reuse, and revoke token families |
| CORS allows every origin with credentials | Any site can make credentialed cross-origin requests | Browser data or session may be exposed | Allow only exact trusted origins; avoid credentialed CORS unless required |

## Checklist for this implementation

- [x] BCrypt is used for seed and registered account passwords.
- [x] Public registration always creates STUDENT; callers cannot request ADMIN.
- [x] JWT uses HS256 with configurable key and 15-minute default expiry.
- [x] Signature and expiry are checked for Bearer requests.
- [x] Current authorities are loaded from the user repository.
- [x] Admin and student routes use separate role checks.
- [x] Session handling is stateless; CSRF is disabled for header-token API requests.
- [x] CORS origins are configured explicitly and credentials are disabled.
- [ ] Production key management, TLS, rate limiting, monitoring, account lifecycle, and refresh-token support need deployment-specific work.
