# Database constraints and indexes

## Constraints

V1 defines primary/unique keys, foreign keys, defaults, nullability, and checks for domain states, dates, scores, team limits, standings totals, and event values. V2 backfills null legacy defaults before making tournament team limits, timestamps, venue status, and announcement priority non-null. It adds sequence/result checks and uniqueness for each standings result position.

Fixture-to-team, score-event-to-team, and standing-to-team foreign keys now restrict team deletion. A team cannot be deleted while it participates in fixtures, has scoring history, or appears in standings. Parent tournament/team/match cascade rules remain where dependent records have no meaning without the parent.

## Index review

- `idx_tournaments_status_start_date` supports status filters ordered by start date.
- `idx_teams_tournament_created` supports a tournament's team list sorted by registration time.
- Existing fixture indexes support tournament schedule, venue conflicts, and team conflict checks.
- Existing match status and score-event `(match_id, minute_occurred)` indexes support live-match and event-timeline queries.
- Existing unique `(team_id, jersey_number)` already supports `team_id` lookups, so V2 drops the redundant standalone `idx_players_team`.
- The standings rank index is rebuilt without the removed derived goal-difference column.

MySQL automatically creates a supporting index for a foreign key where an existing index does not cover it. A substring search using a leading wildcard does not benefit from a conventional B-tree; changing it to full-text search needs product-level search semantics.

## Verification and limits

Migration DDL is reviewed against the V1 constraint names and is Flyway-versioned. Live MySQL constraint/index inspection could not run because the provided account received `Access denied`; no database data was changed by this audit process.
