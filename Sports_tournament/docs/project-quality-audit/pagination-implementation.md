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
| Tournaments | `GET /api/v1/tournaments` | `status`, `search` | `startDate`, `endDate`, `name`, `status` |
| Teams | `GET /api/v1/tournaments/{id}/teams` | `search` (name, short code, college) | `name`, `createdAt`, `id` |
| Players | `GET /api/v1/teams/{id}/players` | — | `fullName`, `jerseyNumber`, `id` |
| Tournament Matches | `GET /api/v1/tournaments/{id}/matches` | `status` (`SCHEDULED`, `LIVE`, `HALF_TIME`, `COMPLETED`, `ABANDONED`) | `fixture.scheduledTime`, `matchStatus`, `id` |
| Live Matches | `GET /api/v1/matches/live` | — | `id`, `currentMinute`, `homeScore` |
| Score Events | `GET /api/v1/matches/{id}/score-events` | — | `minuteOccurred`, `createdAt`, `id` |

## Frontend Integration

- `MatchesPage.tsx` and `matchSlice.ts` now send `status`, `page`, `size`, and `sort` to `GET /api/v1/tournaments/{id}/matches` and reset `matchPage` to `0` when the filter or active tournament changes.
- `TeamsPage.tsx` uses `PaginationControls.tsx` driven by `X-Total-Pages` and `X-Total-Elements`.
