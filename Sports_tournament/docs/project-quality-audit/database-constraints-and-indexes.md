# SportX Database Constraints and Indexes

## Constraints Enforced in MySQL 8

Verified in `information_schema.TABLE_CONSTRAINTS` on `sportx_db`:

- **Primary Keys:** `BIGINT AUTO_INCREMENT` PK on all 13 tables.
- **Unique Constraints:**
  - `roles`: `uq_roles_name` (`name`)
  - `users`: `uq_users_username` (`username`), `uq_users_email` (`email`)
  - `sports`: `uq_sports_name` (`name`)
  - `teams`: `uq_teams_tournament_name` (`tournament_id, name`), `uq_teams_tournament_short_name` (`tournament_id, short_name`)
  - `players`: `uq_players_team_jersey` (`team_id, jersey_number`)
  - `matches`: `uq_matches_fixture` (`fixture_id`) — guarantees 1:1 fixture-to-match relationship
  - `standings`: `uq_standings_tournament_team` (`tournament_id, team_id`)
  - `standing_form_results`: `uq_standing_form_sequence` (`standing_id, sequence_no`)
- **Foreign Keys & Referential Integrity:**
  - `ON DELETE RESTRICT` on historical references (`users.role_id`, `tournaments.sport_id`, `tournaments.organizer_id`, `announcements.author_id`, and via `V2`: `fixtures.home_team_id`, `fixtures.away_team_id`, `standings.team_id`, `score_events.team_id`) to protect match/standing history from accidental deletion.
  - `ON DELETE CASCADE` for owned sub-records (`teams.tournament_id`, `players.team_id`, `fixtures.tournament_id`, `matches.fixture_id`, `score_events.match_id`, `standings.tournament_id`, `standing_form_results.standing_id`, `announcements.tournament_id`).
  - `ON DELETE SET NULL` for optional links (`teams.manager_id`, `fixtures.venue_id`, `fixtures.referee_id`, `score_events.player_id`).
- **Check & Default Constraints:**
  - `sports`: valid category (`TEAM`, `DUAL`, `INDIVIDUAL`), positive squad limits (`max >= min`), positive duration.
  - `tournaments`: `end_date >= start_date`, valid `format` and `status`, `max_teams >= min_teams`.
  - `players`: `jersey_number BETWEEN 1 AND 99`.
  - `fixtures`: `home_team_id <> away_team_id`, valid `status`.
  - `matches`: non-negative scores/minutes, `ended_at >= started_at`, valid `match_status`.
  - `standings`: non-negative counters and `played = won + drawn + lost`.
  - `standing_form_results`: `sequence_no > 0`, `result_code IN ('W', 'D', 'L')`.

## Query-Aligned Indexes

Verified via `information_schema.STATISTICS` on `sportx_db`:

| Table | Index | Columns | Purpose |
|---|---|---|---|
| `tournaments` | `idx_tournaments_status_start_date` | `(status, start_date)` | Active/upcoming filter ordered by start date |
| `teams` | `idx_teams_tournament_registration` | `(tournament_id, registration_status)` | Approved team lookups per tournament |
| `teams` | `idx_teams_tournament_created` | `(tournament_id, created_at)` | Paginated teams sorted by registration time |
| `fixtures` | `idx_fixtures_tournament_scheduled` | `(tournament_id, scheduled_time)` | Match schedule listing per tournament |
| `fixtures` | `idx_fixtures_venue_scheduled` | `(venue_id, scheduled_time)` | 2-hour venue clash detection |
| `fixtures` | `idx_fixtures_home_scheduled` | `(home_team_id, scheduled_time)` | 3-hour home team rest check |
| `fixtures` | `idx_fixtures_away_scheduled` | `(away_team_id, scheduled_time)` | 3-hour away team rest check |
| `matches` | `idx_matches_status` | `(match_status)` | Live match queries |
| `score_events` | `idx_score_events_match` | `(match_id, minute_occurred)` | Chronological match timeline pagination |
| `standings` | `idx_standings_tournament_rank` | `(tournament_id, points, score_for)` | Ranked tournament leaderboard |
| `announcements` | `idx_announcements_tournament_created` | `(tournament_id, created_at)` | Latest tournament alerts |

Redundant `idx_players_team` was dropped in `V2` because `uq_players_team_jersey (team_id, jersey_number)` already serves leading `team_id` lookups.
