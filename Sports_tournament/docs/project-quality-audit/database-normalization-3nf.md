# SportX Database Normalization (1NF, 2NF, 3NF)

## Database Engine & Schema Strategy

SportX uses **MySQL 8** (`sportx_db`) managed exclusively by Flyway migrations (`V1__create_sportx_schema.sql`, `V2__normalize_standings_and_query_indexes.sql`, `V3__align_standing_form_result_column.sql`). Hibernate runs with `ddl-auto: validate` so tables and existing records are never dropped or modified automatically.

## Normal Form Compliance

1. **First Normal Form (1NF):**
   - Every table has an atomic primary key (`BIGINT AUTO_INCREMENT`) and atomic column values.
   - `V2` replaced the packed `standings.form_guide` string with a dedicated normalized child table `standing_form_results (id, standing_id, sequence_no, result_code)` storing one outcome (`W`, `D`, `L`) per row.
2. **Second Normal Form (2NF):**
   - All tables use single-column surrogate `id` primary keys, eliminating partial key dependencies.
   - Natural composite keys (`(tournament_id, name)`, `(tournament_id, short_name)` on `teams`; `(team_id, jersey_number)` on `players`; `(tournament_id, team_id)` on `standings`; `(standing_id, sequence_no)` on `standing_form_results`) are enforced via `UNIQUE` constraints.
3. **Third Normal Form (3NF):**
   - No transitive dependencies between non-key attributes: `teams` references `tournaments`, `players` references `teams`, `matches` references `fixtures` (1:1), and `users` references `roles`.
   - `V2` removed score-derived columns (`matches.winner_team_id`, `matches.is_draw`, and `standings.goal_difference`), which are now computed directly from `home_score`/`away_score` and `score_for`/`score_against`.
   - **Documented Aggregate:** `standings` retains `played`, `won`, `drawn`, `lost`, `score_for`, `score_against`, and `points` as a transactionally maintained leaderboard projection updated atomically inside `MatchService.finalizeMatch` and guarded by `chk_standings_results`.

## Live MySQL 8 Verification

Verified directly against `sportx_db` on `localhost:3306`:
- `flyway_schema_history`: Versions `1`, `2`, and `3` applied (`success = 1`).
- 13 application tables present (`roles`, `users`, `sports`, `venues`, `tournaments`, `teams`, `players`, `fixtures`, `matches`, `score_events`, `standings`, `standing_form_results`, `announcements`).

## 3NF ER Diagram

Full standalone diagram: [er-diagram-3nf.md](./er-diagram-3nf.md) | PNG Image: [sportx-3nf-er-diagram.png](./sportx-3nf-er-diagram.png) | SVG Vector: [sportx-3nf-er-diagram.svg](./sportx-3nf-er-diagram.svg)

![SportX 3NF ER Diagram](./sportx-3nf-er-diagram.png)

```text
+------------------+     1:N     +------------------+     1:N     +------------------+
|      roles       | ----------> |      users       | ----------> |   tournaments    |
+------------------+   role_id   +------------------+ organizer_id+------------------+
                                     |           |                   |   |   |   |
                 0..N manager_id     |           | 0..N referee_id   |   |   |   | 1:N
              +----------------------+           +----------+        |   |   |   +--> announcements
              v                                             |        |   |   |
+----------------------------------+  1:N tournament_id     |        |   |   +--> standings [3NF: no goal_difference/form_guide]
|              teams               | <----------------------+--------+   |            |
+----------------------------------+                        |            |            | 1:N standing_id [1NF]
| PK id, FK tournament_id,         |                        |            |            v
| FK manager_id                    |                        |            |     standing_form_results (W/D/L rows)
+---+---------------+--------------+                        |            |
    | 1:N           | 1:N home_team_id / away_team_id       |            |
    v               v                                       v            v
+--------+     +---------------------------------------------------------+     0..N venue_id     +--------+
|players |     |                        fixtures                         | <------------------ | venues |
+--------+     +---------------------------------------------------------+                     +--------+
    |                                       |
    |                                       | 1:1 (fixture_id UNIQUE)
    |                                       v
    |          +---------------------------------------------------------+
    |          |          matches [3NF: no winner_team_id / is_draw]     |
    |          +----------------------------+----------------------------+
    |                                       | 1:N match_id
    | 0..N player_id (SET NULL)             v
    +-----------------------------> +---------------+  <-- 1:N team_id (teams)
                                    | score_events  |
                                    +---------------+
```

> `sports` links `1:N` (`sport_id`) to `tournaments`. See [er-diagram-3nf.md](./er-diagram-3nf.md) for all column details, `UNIQUE` constraints, and `ON DELETE` rules.
