# Login and refresh

The implementation uses `Header.Payload.Signature` access tokens. The payload is encoded and readable. `JwtService` verifies the signature and expiration with the externally supplied `library.signing-key`; it does not store passwords or refresh values in claims.

~~~mermaid
sequenceDiagram
    Client->>API: POST login with credentials
    API->>Database: Check user and store grant digest
    API-->>Client: JWT and opaque refresh token
    Client->>API: Bearer JWT
    API->>API: Verify signature, expiry and permissions
    API-->>Client: Resource or 401/403
    Client->>API: POST refresh
    API->>Database: Consume valid digest and insert replacement
    API-->>Client: New pair or 401
    Client->>API: POST logout
    API->>Database: Delete current grant
    API-->>Client: 204
~~~
