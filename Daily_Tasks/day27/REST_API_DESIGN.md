# SportX REST API design

This is a proposed contract based on the Spring Boot backend's controllers, DTOs, and security rules. Existing routes include `/auth/register`, `/auth/login`, `/auth/me`, `/tournaments/{id}/fixtures/generate`, `/matches/{id}/finalize`, and `/standings/tournament/{tournamentId}`, all under `/api/v1`. The table proposes resource-oriented equivalents where appropriate. Venue availability, separate match creation, and statistics routes are design proposals. The current fixture workflow already creates a match record, so adopting separate creation would require changing that workflow.

## Access rules

Public tournament, fixture, and result reads are available to viewers without credentials. Protected requests carry an access token in `Authorization: Bearer <token>`. Admins have administrative access, organisers manage their own tournaments, team managers manage assigned teams, and referees can score assigned matches. Check both authority and ownership or assignment on each write. Team manager is a business responsibility tied to a team's manager assignment. The backend uses the spelling `ORGANIZER`. Self-registration must never let a caller grant themselves privileged access.

## Endpoint contract

The status column lists the success code first and common route-specific errors afterward. Across protected routes, missing or invalid credentials return 401. A caller who lacks permission gets 403. Malformed JSON returns 400, a missing resource returns 404, invalid field values return 422, and a conflict with current state returns 409.

| Module | Resource | HTTP Method | Endpoint | Purpose | Request Body / Parameters | Expected Response | Status Code |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Auth | Users | POST | `/api/v1/users` | Register a user | Name, email, password | User summary and Location | 201, 409, 422 |
| Auth | Sessions | POST | `/api/v1/sessions` | Log in and issue tokens | Email, password | Token response | 200, 401 |
| Auth | Current user | GET | `/api/v1/users/me` | Read own account | Bearer token | User summary | 200, 401 |
| Tournament | Tournaments | POST | `/api/v1/tournaments` | Create a tournament | Tournament fields | Tournament and Location | 201, 422 |
| Tournament | Tournaments | GET | `/api/v1/tournaments` | List visible tournaments, including public ones | Optional status, sportId, page, size | Tournament page | 200, 400 |
| Tournament | Tournaments | GET | `/api/v1/tournaments/{id}` | Read a tournament | Tournament ID | Tournament | 200, 404 |
| Tournament | Tournaments | PUT | `/api/v1/tournaments/{id}` | Replace editable details | Complete writable representation | Updated tournament | 200, 404, 409, 422 |
| Tournament | Tournaments | PATCH | `/api/v1/tournaments/{id}` | Change selected details | Fields such as name or endDate | Updated tournament | 200, 404, 409, 422 |
| Tournament | Tournaments | DELETE | `/api/v1/tournaments/{id}` | Remove an eligible draft | Tournament ID | Empty body | 204, 404, 409 |
| Teams and players | Teams | POST | `/api/v1/teams` | Register a team | tournamentId, name, shortName, collegeName | Team and Location | 201, 404, 409, 422 |
| Teams and players | Teams | GET | `/api/v1/tournaments/{id}/teams` | List tournament teams | Tournament ID | Team array | 200, 404 |
| Teams and players | Teams | GET | `/api/v1/teams/{id}` | Read team details | Team ID | Team | 200, 404 |
| Teams and players | Players | POST | `/api/v1/teams/{id}/players` | Add a roster member | Full name, jersey number, position | Player and Location | 201, 404, 409, 422 |
| Teams and players | Players | PATCH | `/api/v1/players/{id}` | Edit roster details | Selected roster fields | Updated player | 200, 404, 409, 422 |
| Teams and players | Players | DELETE | `/api/v1/players/{id}` | Remove an eligible roster member | Player ID | Empty body | 204, 404, 409 |
| Fixtures | Fixture batches | POST | `/api/v1/tournaments/{id}/fixture-batches` | Generate a fixture batch | Tournament ID | Batch and Location | 201, 404, 409 |
| Fixtures | Fixture batches | GET | `/api/v1/tournaments/{id}/fixture-batches/{batchId}` | Read generated fixtures in a batch | Tournament and batch IDs | Batch with fixture IDs | 200, 404 |
| Fixtures | Fixtures | GET | `/api/v1/tournaments/{id}/fixtures` | List visible fixtures, including public schedules | Tournament ID, optional date | Fixture array | 200, 404 |
| Fixtures | Fixtures | PATCH | `/api/v1/fixtures/{id}` | Reschedule a fixture | scheduledAt, venueId, refereeId as needed | Updated fixture | 200, 404, 409, 422 |
| Fixtures | Venues | GET | `/api/v1/venues/{id}/availability` | Check a booking window | from, to with time zones | Availability flag | 200, 404, 422 |
| Matches | Matches | POST | `/api/v1/matches` | Create one match for a fixture | fixtureId | Match and Location | 201, 404, 409 |
| Matches | Matches | GET | `/api/v1/matches/{id}` | Read match details | Match ID | Match | 200, 404 |
| Matches | Matches | PATCH | `/api/v1/matches/{id}` | Change match state | status | Updated match | 200, 404, 409, 422 |
| Scoring | Score events | POST | `/api/v1/matches/{id}/score-events` | Submit a scoring event | teamId, playerId when known, eventType, minuteOccurred | Score event and Location | 201, 404, 409, 422 |
| Scoring | Score events | GET | `/api/v1/matches/{id}/score-events` | Read the scoring timeline | Match ID | Event array | 200, 404 |
| Scoring | Score events | GET | `/api/v1/matches/{id}/score-events/{eventId}` | Read one event | Match ID and event ID | Event | 200, 404 |
| Results | Match result | PUT | `/api/v1/matches/{id}/result` | Record final scores once, or repeat the same submission | homeScore, awayScore | Final result and Location on creation | 201, 200, 404, 409, 422 |
| Results | Match result | GET | `/api/v1/matches/{id}/result` | Read the final result, publicly if visible | Match ID | Final score and status | 200, 404 |
| Standings and statistics | Standings | GET | `/api/v1/tournaments/{id}/standings` | Read the ranking table | Tournament ID | Standing entries | 200, 404 |
| Standings and statistics | Team statistics | GET | `/api/v1/teams/{id}/statistics` | Read team totals | Team ID | Played, won, points and related totals | 200, 404 |
| Standings and statistics | Player statistics | GET | `/api/v1/players/{id}/statistics` | Read a player's scoring totals | Player ID | Scoring summary | 200, 404 |
| Public access | Tournament results | GET | `/api/v1/tournaments/{id}/results` | List published final results | Tournament ID | Result array | 200, 404 |

The public tournament and fixture routes use the same URLs as the other read clients. Public payloads contain only publishable fields. Auth responses never include a password or password hash, and public player payloads omit contact details and student identifiers. Availability is a read and does not reserve a slot. The scheduling write rechecks overlaps. A final result and its standings updates should commit together, with a repeated identical PUT returning the stored result without awarding points twice. A different final result submitted to an already finalised match returns 409.

## JSON examples

Create a tournament, then read its public summary.

```json
{"name":"Winter Football Cup","sportId":1,"format":"ROUND_ROBIN","startDate":"2027-01-05","endDate":"2027-01-14","minTeams":4,"maxTeams":8}
```

```json
{"id":10,"name":"Winter Football Cup","sportId":1,"format":"ROUND_ROBIN","startDate":"2027-01-05","endDate":"2027-01-14"}
```

Register a team and add a player to its roster using separate requests.

```json
{"tournamentId":10,"name":"North Hawks","shortName":"HAW","collegeName":"North College"}
```

```json
{"fullName":"Aarav Menon","jerseyNumber":9,"position":"Forward","studentRollNo":"ST011","isCaptain":false}
```

Submit a goal event.

```json
{"teamId":7,"playerId":11,"eventType":"GOAL","minuteOccurred":27}
```

Submit the final score, then read the result.

```json
{"homeScore":2,"awayScore":1}
```

```json
{"matchId":42,"status":"COMPLETED","homeScore":2,"awayScore":1}
```

## Design review checklist

- [x] Collections use plural nouns and every route starts with /api/v1.
- [x] Nesting reflects ownership or a collection within its parent.
- [x] Methods and success codes match the requested operation.
- [x] Request fields and response shapes are consistent with the examples.
- [x] Protected writes check the caller's role and ownership or assignment.
- [x] GET requests leave business data unchanged.
- [x] Repeating a final-result PUT leaves standings unchanged after the first successful write.
- [x] Public and authentication responses omit sensitive fields.
