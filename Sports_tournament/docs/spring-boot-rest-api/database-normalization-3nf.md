# SportX database normalization review

## Existing schema

Flyway V1 defines the SportX relational model: roles, users, sports, venues, tournaments, teams, players, fixtures, matches, score events, standings, and announcements. Identifiers and foreign keys represent the relationships; there are no comma-separated collections in the core relation fields.

## Changes

V2 removes two derived values from canonical rows: `matches.is_draw` and `matches.winner_team_id` are now computed from the stored home and away scores. `standings.goal_difference` is computed from `score_for - score_against`. The repeating `standings.form_guide` string is replaced by one `standing_form_results` row per result, with sequence and result checks. The migration copies the most recent five existing outcomes before dropping the old field.

The standings totals (played/won/drawn/lost/points/score totals) remain a deliberately maintained aggregate projection for fast tournament-table reads. `StandingService` updates it in the same transaction as match finalization. Replacing this projection with on-demand aggregates is a future trade-off, not a claim that these stored counters are canonical facts.

## Important files

- `backend/src/main/resources/db/migration/V1__create_sportx_schema.sql`
- `backend/src/main/resources/db/migration/V2__normalize_standings_and_query_indexes.sql`
- `backend/src/main/java/com/sportx/backend/entity/StandingEntity.java`
- `backend/src/main/java/com/sportx/backend/entity/StandingFormResultEntity.java`
- `backend/src/main/java/com/sportx/backend/service/StandingService.java`

## Verification and limits

`DatabaseMigrationTest` applies V1 to H2 in MySQL mode and executes the exact V2 form-result data-copy statement, asserting the retained five results. The MySQL-specific DDL in V2 still requires a successful MySQL migration check; the supplied MySQL login was rejected, so live database migration and existing-record verification remain unconfirmed.
