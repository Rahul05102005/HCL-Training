# Sports Tournament Project Reports

These five reports use the proposed schema in Day 19's `day19_sportx` database. The Core Java tournament application still uses in-memory repositories; this report file is written for the proposed MySQL tables and is not connected to the application.

## 1. Tournament participation

- **Purpose:** See how many teams and players are registered for each tournament.
- **Tables:** `tournament`, `team`, `player`.
- **Joins:** LEFT JOIN from tournament to teams and rosters so empty tournaments remain visible.
- **Grouping:** Tournament ID and name.
- **Aggregates:** `COUNT(DISTINCT team_id)`, `COUNT(DISTINCT person_id)`.
- **Expected output:** One row per tournament with team and player totals.
- **Why useful:** Helps organizers check registration coverage. DISTINCT prevents player counts from being multiplied by the team-to-player joins.

## 2. Match scorelines

- **Purpose:** Display fixture, teams, status, score, and winner.
- **Tables:** `fixture`, `tournament`, `team` (home and away aliases), `match_record`, optional winner team.
- **Joins:** INNER JOIN for required tournament and team context; LEFT JOIN for a match that may not yet exist and for an optional winner.
- **Grouping/aggregates:** None; this is a row-level operational report.
- **Expected output:** One row per fixture, with NULL score/status where no Match has been recorded yet.
- **Why useful:** Gives coordinators a readable fixture and result list.

## 3. Player scoring contribution

- **Purpose:** Summarize recorded scoring events for each player in each tournament.
- **Tables:** `tournament`, `team`, `player`, `person`, `score_event`, `match_record`, `fixture`.
- **Joins:** INNER JOIN for each player's tournament/team identity; a filtered event subquery joins through Match and Fixture to scope scores to the same tournament; LEFT JOIN retains players without a scoring event.
- **Grouping:** Tournament, player, and team identifiers/names.
- **Aggregates:** `COUNT(score_event_id)`, `SUM(points_awarded)`, `AVG(minute_offset)`.
- **Expected output:** One row per player with event count, awarded points, and average event minute (NULL average when no event exists).
- **Why useful:** Offers a simple performance summary. Only the score-event branch is one-to-many, and no other multi-row branch is joined to inflate those totals.

## 4. Referee workload

- **Purpose:** Count fixture assignments and recorded matches for each referee.
- **Tables:** `referee`, `person`, `fixture`, `match_record`.
- **Joins:** INNER JOIN to obtain required person details, then LEFT JOIN to assignments and matches.
- **Grouping:** Referee ID and name.
- **Aggregates:** `COUNT(DISTINCT fixture_id)`, `COUNT(DISTINCT match_id)`.
- **Expected output:** One row per referee, including zero assignments if present.
- **Why useful:** Helps distribute officiating work. DISTINCT protects counts if the query is later extended with additional match detail.

## 5. Tournament activity and scoring

- **Purpose:** Show fixtures, recorded matches, total score events as goals/points, and average combined score per recorded match.
- **Tables:** `tournament`, `fixture`, `match_record`.
- **Joins:** LEFT JOIN so tournaments without fixtures can be considered; a HAVING condition keeps tournaments with at least one fixture in this report.
- **Grouping:** Tournament ID and name.
- **Aggregates:** `COUNT(DISTINCT fixture_id)`, `COUNT(DISTINCT match_id)`, `SUM(home_score + away_score)`, `AVG(home_score + away_score)`.
- **Expected output:** One row per active tournament in the schedule with fixture and scoring totals.
- **Why useful:** Provides a compact event activity overview. Fixture to match is one-to-zero/one in the schema, so score fields do not multiply across multiple match rows.

All joins follow the primary and foreign keys in Day 19's SportX schema. The seed data has one fixture/match per tournament, two teams per fixture, and one player per team, making these reports easy to check by hand.
