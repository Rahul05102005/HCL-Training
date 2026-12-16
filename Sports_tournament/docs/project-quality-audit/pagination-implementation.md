# SportX Pagination, Sorting, and Filtering

## Backend Implementation

`PaginationSupport` (`backend/src/main/java/com/sportx/backend/util/PaginationSupport.java`) enforces:
- Zero-based `page >= 0`
- Bounded `size` between `1` and `100` (default `20`)
- Per-endpoint sort allowlists (invalid sort fields or directions return `400 Bad Request`)
- Standard pagination headers: `X-Total-Elements`, `X-Total-Count`, `X-Page`, `X-Page-Size`, `X-Total-Pages`, `X-Has-Next`, `X-Has-Previous`

### Endpoints Supporting Paging, Sorting & Filtering

| Resource | Endpoint | Filters | Sort Allowlist |
|---|---|---|---|
| Tournaments | `GET /api/v1/tournaments` | `status`, `search` (always paginated, default `0`/`20`) | `startDate`, `endDate`, `name`, `status` |
| Teams | `GET /api/v1/tournaments/{id}/teams` | `search` (name, short code, college) | `name`, `createdAt`, `id` |
| Players | `GET /api/v1/teams/{id}/players` | `search` (name, position, roll no), `eligible` (`true`/`false`) | `fullName`, `jerseyNumber`, `id` |
| Tournament Matches | `GET /api/v1/tournaments/{id}/matches` | `status` (`SCHEDULED`, `LIVE`, `HALF_TIME`, `COMPLETED`, `ABANDONED`) | `fixture.scheduledTime`, `matchStatus`, `id` |
| Live Matches | `GET /api/v1/matches/live` | — | `id`, `currentMinute`, `homeScore` |
| Score Events | `GET /api/v1/matches/{id}/score-events` | — | `minuteOccurred`, `createdAt`, `id` |

## Frontend Integration

- `TeamsPage.tsx` and `tournamentSlice.ts` expose a team search bar, player search bar, and eligibility filter dropdown connected to the backend APIs, resetting pages on filter changes and rendering loading/empty/error states with Retry.
- `MatchesPage.tsx` and `matchSlice.ts` pass `status`, `page`, `size`, and `sort` to `GET /api/v1/tournaments/{id}/matches`.
