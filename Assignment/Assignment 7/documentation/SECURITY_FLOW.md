# Login and protected-request flow

```mermaid
sequenceDiagram
    actor User
    participant Client
    participant AuthController
    participant AuthService
    participant Manager as AuthenticationManager
    participant BCrypt as PasswordEncoder
    participant DB as H2 UserRepository
    participant JWT as JwtService
    participant Filter as JWT filter
    participant Rules as Spring Security
    participant Controller as Protected controller
    User->>Client: Enter username and password
    Client->>AuthController: POST /api/auth/login
    AuthController->>AuthService: login(credentials)
    AuthService->>Manager: authenticate(username, password)
    Manager->>DB: Load user and stored hash
    DB-->>Manager: UserDetails and BCrypt hash
    Manager->>BCrypt: Compare submitted password with hash
    BCrypt-->>Manager: Match or reject
    Manager-->>AuthService: Authenticated principal
    AuthService->>JWT: Sign username, role, issue time, expiry
    JWT-->>Client: Return Bearer access token
    Client->>Filter: Protected request + Bearer token
    Filter->>JWT: Verify signature and expiry; extract subject
    JWT-->>Filter: Valid claims or reject
    Filter->>DB: Reload user's current authorities
    Filter->>Rules: Set authenticated principal and role
    Rules->>Rules: Check URL role rule
    alt Required role matches
        Rules->>Controller: Continue request
        Controller-->>Client: 200 response
    else Missing, malformed, invalid, or expired token
        Rules-->>Client: 401 Unauthorized
    else Valid user has another role
        Rules-->>Client: 403 Forbidden
    end
```

## Filter summary

The filter runs once per request before `UsernamePasswordAuthenticationFilter`. It looks for `Bearer `, parses the JWT using the configured key, and lets JJWT check the signature and expiration. It then loads the current account and authorities from the database, creates an authenticated principal, and sets it in `SecurityContextHolder`. The URL rules use those authorities. A parsing failure clears the security context; protected routes then return 401. An authenticated user with the wrong role receives 403. The filter never treats the role written by a caller as trusted input.
