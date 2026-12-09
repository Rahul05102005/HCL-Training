# Day 21 database improvements

These additions extend the MySQL 8.0+ schema in `database/schema.sql`. That schema already defines primary and foreign keys, required columns, unique keys, defaults, and several checks. This work adds ten checks, two indexes, and one reporting view without replacing those existing rules, indexes, or `tournament_summary_view`.

## Applying the scripts

Use the same MySQL database that was built from `schema.sql` and `seed.sql`. Review the existing data first; every row must satisfy a new check before MySQL will accept it. Apply each script once, in this order:

1. `schema/day21-business-rules.sql`
2. `indexes/day21-indexes.sql`
3. `views/day21-reporting-view.sql`

The constraint and index scripts are one-time changes. The view script can be run again to replace its definition. MySQL enforces `CHECK` constraints starting with 8.0.16.

## Business rules added

| Constraint | Table and rule | Reason |
| --- | --- | --- |
| `chk_tournaments_capacity` | `tournaments.max_teams >= 2` | A tournament needs at least two teams to hold a match. |
| `chk_tournaments_points_nonnegative` | Win, draw, and loss points are zero or greater. | A result cannot subtract points through the scoring configuration. |
| `chk_venues_positive_capacity` | `venues.capacity > 0` | A venue must accommodate at least one spectator/participant. |
| `chk_venues_positive_field` | `venues.field_number > 0` | Fields are numbered from one. |
| `chk_fixtures_positive_round` | `fixtures.round_number > 0` | A fixture must belong to a numbered round. |
| `chk_matches_nonnegative_minute` | `matches.current_minute >= 0` | A match clock cannot be negative. |
| `chk_matches_finish_after_start` | When both timestamps exist, `finished_at >= started_at`. | A match cannot finish before it starts. |
| `chk_score_events_nonnegative_minute` | `score_events.minute_offset >= 0` | A match event cannot occur before minute zero. |
| `chk_score_events_nonnegative_points` | `score_events.points_awarded >= 0` | An event cannot subtract points. |
| `chk_standings_nonnegative_totals` | Played/outcome/points/goal/fair-play totals are nonnegative and rank is positive. | Standings are counts and a rank starts at one. |

The application schema already supplies these relevant rules: table primary keys; foreign keys with explicit delete behavior; required (`NOT NULL`) fields; unique usernames, emails, team names/short names within a tournament, player jersey numbers within a team, player roll numbers, one match per fixture, one standing per tournament/team, and referee assignment uniqueness; defaults for status, scores, and counters; date ordering; valid enum-like values; nonnegative match scores; player age/jersey ranges; and standing played/goal-difference arithmetic. They are not duplicated in the Day 21 script.

## Two new indexes

1. **`idx_teams_tournament_registration`** on `teams(tournament_id, registration_status)`. It supports the approved-team lookup in `TeamRepository.findApprovedTeamsByTournamentId`, which filters by a tournament and registration status. Leading with the tournament also preserves efficient tournament-only team lookups. It lets MySQL narrow the candidates using both predicates instead of filtering all rows for one tournament. The index uses extra disk and makes team insertions and registration-status changes slightly more expensive.
2. **`idx_announcements_tournament_created`** on `announcements(tournament_id, created_at)`. It supports `AnnouncementRepository.findByTournamentIdOrderByCreatedAtDesc`, used to show recent tournament announcements. The equality filter followed by the requested sort matches the B-tree column order, reducing rows scanned and potentially avoiding a separate sort. It uses extra disk and adds a small cost to announcement inserts or timestamp changes.

The six indexes in the existing `database/indexes.sql` remain existing project features and are not counted as these two additions.

## Reporting view

`vw_tournament_performance` returns tournament ID, name, status, start/end dates, approved registered-team count, total match count, completed-match count, and pending-match count (`UPCOMING` or `LIVE`). It starts from every tournament and left-joins fixtures and matches, so tournaments with no fixtures or matches remain in the report. Approved team totals are calculated in a separate correlated count, avoiding inflated counts from joining two independent one-to-many relationships. It reads no user or credential data.

Example:

```sql
SELECT *
FROM vw_tournament_performance
ORDER BY start_date, tournament_id;
```

## Verification

The existing Day 21 training notes in `Daily_Tasks/day21/TestResults.md` record prior MySQL verification for a different, day-19 SportX schema. Those results do not verify these new plural-table `sportx_db` scripts and are not claimed as Day 21 results here.

For this change, verify against the project schema in an isolated MySQL 8.0.16+ database:

- Inspect existing values for each new predicate before applying the constraint script; reject/defer the migration if any rows fail.
- Run `SHOW CREATE TABLE` for `tournaments`, `venues`, `fixtures`, `matches`, `score_events`, and `standings` to confirm all ten named checks.
- Query `information_schema.statistics` for the two named indexes and confirm their column order.
- Query `information_schema.views` and select from `vw_tournament_performance`.
- Compare report counts with the base tables for one tournament with teams/matches and one empty tournament. In particular, check that adding multiple teams and multiple fixtures does not multiply either count.
- In a disposable copy, try `max_teams = 1`, `capacity = 0`, `round_number = 0`, a negative score-event minute, and `played = -1`; each update should fail with a check-constraint error. Roll each test back and confirm valid rows remain unchanged.

**Execution status:** No MySQL client/server was available in the local workspace when these files were prepared, so the migration scripts and database-level rejection cases have not been executed here. Existing backend tests are run separately and do not substitute for MySQL migration verification.

## Schema and application boundary

The hand-maintained MySQL DDL (`database/schema.sql`) and Spring JPA entities are not column-for-column identical (for example, the DDL stores `password_hash`, while `UserEntity` maps `password`). These Day 21 SQL files intentionally target the existing DDL and its table names, as the training task requests. Review that existing schema/entity drift before applying the DDL to a database used by the running backend; these scripts do not attempt a schema conversion or modify backend behavior.
