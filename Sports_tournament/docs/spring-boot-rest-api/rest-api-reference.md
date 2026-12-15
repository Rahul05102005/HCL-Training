# SportX REST API reference

Base path: `/api/v1`. Successful endpoints use `{ "success": true, "message": "...", "data": ... }`. Unless marked public, send `Authorization: Bearer <access-token>`. Requests use JSON; success responses are JSON and errors use RFC Problem Details (`application/problem+json`).

## Authentication

| Method and path | Purpose | Access | Success |
|---|---|---|---|
| `POST /auth/register` | Register an organizer, referee, or player | Public | 201; `ApiResponse<AuthResponse>` |
| `POST /auth/login` | Username/email and password login | Public | 200; access/refresh tokens and user DTO |
| `POST /auth/google` | Google sign-in using a verified Google ID token | Public | 200 |
| `POST /auth/refresh` | Rotate tokens from a valid refresh token | Public | 200 |
| `GET /auth/me` | Current caller profile | Authenticated | 200; `UserSummaryDto` |

Registration example:

```json
{
  "username": "coach_k",
  "email": "coach@example.edu",
  "password": "securePass123",
  "fullName": "K. Coach",
  "phone": "+91 90000 00000",
  "role": "ROLE_ORGANIZER"
}
```

Public signup cannot create an administrator account. Duplicate username or email returns 409.

Google sign-in requires `{ "credential": "<Google ID token>" }` and a backend `GOOGLE_CLIENT_ID` matching the frontend OAuth client. The backend rejects invalid, expired, unverified-email, or wrong-audience tokens.

## Tournaments

| Method and path | Purpose | Access | Success |
|---|---|---|---|
| `GET /tournaments` | List/filter/search tournaments | Public | 200; array of `TournamentResponseDto` |
| `GET /tournaments/{id}` | Tournament details | Public | 200 |
| `POST /tournaments` | Create tournament | Admin or organizer | 201 |
| `PUT /tournaments/{id}` | Replace editable tournament fields | Tournament owner/admin | 200 |
| `PATCH /tournaments/{id}` | Update supplied tournament fields | Tournament owner/admin | 200 |
| `DELETE /tournaments/{id}` | Delete an empty tournament | Tournament owner/admin | 204; 409 when dependent records exist |
| `POST /tournaments/{id}/fixtures/generate` | Generate fixtures | Tournament owner/admin per method security | 200; match array |
| `GET /tournaments/{id}/pulse` | Tournament dashboard aggregate | Public | 200 |

List query parameters: optional `status`, `search`, `page` (zero-based), `size` (default 20, maximum 100), `sort` (`startDate`, `endDate`, `name`, `status`), and `direction` (`asc` or `desc`). Paging is enabled by any paging/sort parameter. Results remain arrays in `data`; metadata headers include `X-Total-Elements`, `X-Total-Count` (compatibility alias), `X-Page`, `X-Page-Size`, `X-Total-Pages`, `X-Has-Next`, and `X-Has-Previous`.

Create example:

```json
{
  "name": "Tamil Nadu Cup",
  "sportId": 1,
  "format": "ROUND_ROBIN",
  "startDate": "2027-02-10",
  "endDate": "2027-02-15",
  "minTeams": 4,
  "maxTeams": 16,
  "description": "Inter-collegiate tournament"
}
```

## Teams and players

| Method and path | Purpose | Access | Success |
|---|---|---|---|
| `POST /teams` | Register a team | Authenticated role permitted by security rules | 201; `TeamResponseDto` |
| `GET /tournaments/{tournamentId}/teams` | List tournament teams | Public | 200; array |
| `GET /teams/{id}/players` | List roster | Public | 200; array |
| `GET /teams/{id}` | Team detail | Public | 200 |
| `POST /teams/{id}/players` | Add a roster member | Team manager per method security | 201; `PlayerResponseDto` |

Team and roster lists accept `page` (zero-based, default 0), `size` (default 20, max 100), `sort` (team `name`/`collegeName`/`createdAt`; roster `fullName`/`jerseyNumber`/`id`), and `direction`. Match, live-match, and score-event lists also accept bounded page/size plus their endpoint-specific sort fields. They return the same pagination headers listed above.

Team creation requires `name`, `collegeName`, and positive `tournamentId`. Player creation requires `fullName`; optional email and jersey number are validated when supplied.

## Matches, scoring, and standings

| Method and path | Purpose | Access | Success |
|---|---|---|---|
| `POST /fixtures` | Schedule fixture | Admin/organizer | 201; fixture DTO |
| `GET /tournaments/{tournamentId}/matches` | List tournament matches | Public | 200; array |
| `GET /matches/live` | List live matches | Public | 200; array |
| `GET /matches/{id}` | Match detail | Public | 200 |
| `POST /matches/{id}/score-events` | Record score event | Admin/organizer/referee | 201 |
| `GET /matches/{id}/score-events` | Match event timeline | Public | 200; array |
| `POST /matches/{id}/finalize` | Finalize score and update standings atomically | Admin/organizer/referee | 200; match DTO |
| `GET /standings/tournament/{tournamentId}` | Ranked standings | Public | 200; array |
| `GET /sports` | Sports catalog | Public | 200; array |
| `GET /venues` | Venue catalog | Public | 200; array |

Finalization example:

```json
{ "homeScore": 2, "awayScore": 1, "notes": "Second-half winner" }
```

## Error status codes

- 400: invalid JSON, validation failure, or business rule rejection.
- 401: missing/invalid credentials or bad username/password.
- 403: authenticated caller lacks the required role or ownership.
- 404: referenced resource was not found.
- 409: duplicate username/email or scheduling/resource conflict.
- 500: unexpected server problem; response does not expose internal exception text.

Error bodies follow RFC Problem Details with `type`, `title`, `status`, `detail`, and `instance`, plus SportX-compatible `message`, `timestamp`, and optional `details` extensions.
