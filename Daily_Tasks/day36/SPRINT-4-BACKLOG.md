# Sprint 4 backlog

| ID | User story / task | Priority | Points | Acceptance criteria | Status |
|---|---|---:|---:|---|---|
| S4-01 | Configure BCrypt password hashing | High | 3 | Stored passwords are BCrypt hashes and authentication tests pass | Planned |
| S4-02 | Add UserDetailsService integration | High | 5 | Users load by username and disabled users are rejected | Planned |
| S4-03 | Secure every protected SportX route | High | 5 | Unauthenticated requests return 401 and unauthorized roles return 403 | Planned |
| S4-04 | Verify role and ownership authorization | High | 5 | Organizer and team-manager ownership checks pass for positive and negative cases | Planned |
| S4-05 | Test JWT access-token expiry | High | 3 | Expired or malformed tokens cannot access protected APIs | Planned |
| S4-06 | Test refresh-token rotation and logout | High | 5 | Refresh tokens rotate, revoke on logout and cannot be reused | Planned |
| S4-07 | Automate protected API collection tests | Medium | 3 | CI starts the app and passes login, 401 and 403 collection requests | Planned |
