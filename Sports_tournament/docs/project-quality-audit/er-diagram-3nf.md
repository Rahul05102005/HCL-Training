# SportX – 3NF Database ER Diagram (`sportx_db`)

This diagram documents the live **MySQL 8** schema (`13` tables) created and migrated by Flyway ([`V1`](../../backend/src/main/resources/db/migration/V1__create_sportx_schema.sql), [`V2`](../../backend/src/main/resources/db/migration/V2__normalize_standings_and_query_indexes.sql), and [`V3`](../../backend/src/main/resources/db/migration/V3__align_standing_form_result_column.sql)).

## 1. Visual Diagram (Image)

![SportX 3NF ER Diagram](./sportx-3nf-er-diagram.png)

*(Vector version also saved at [sportx-3nf-er-diagram.svg](./sportx-3nf-er-diagram.svg).)*

---

## 2. Clear Text / ASCII ER Diagram (Readable in Any Editor)

```text
+------------------+       1:N (role_id)       +----------------------------------------+
|      roles       | ------------------------> |                 users                  |
+------------------+   RESTRICT                +----------------------------------------+
| PK id            |                           | PK id                                  |
| UK name          |                           | FK role_id -> roles.id                 |
|    description   |                           | UK username, email                     |
+------------------+                           |    full_name, phone, password_hash     |
                                               |    active, created_at, updated_at      |
                                               +---+---------------+----------------+---+
                                                   |               |                |
        +------------------------------------------+               |                |
        | 1:N (organizer_id) RESTRICT                              | 0..N           | 0..N
        v                                                          | (manager_id)   | (referee_id)
+-----------------------------------+       +--------------+       | SET NULL       | SET NULL
|            tournaments            | <---- |    sports    |       |                |
+-----------------------------------+  1:N  +--------------+       |                |
| PK id                             |  sp_  | PK id        |       |                |
| FK sport_id -> sports.id          |  id   | UK name      |       |                |
| FK organizer_id -> users.id       |       |    category  |       |                |
|    name, format, status           |       |    min/max   |       |                |
|    start_date, end_date           |       |    duration  |       |                |
|    min_teams, max_teams           |       +--------------+       |                |
+--+-------------+---------------+--+                              |                |
   |             |               |                                 |                |
   | 1:N         | 1:N           | 1:N (tournament_id)             |                |
   | CASCADE     | CASCADE       v CASCADE                         |                |
   |             |      +---------------------------------------+  |                |
   |             |      |                 teams                 | <+                |
   |             |      +---------------------------------------+                   |
   |             |      | PK id                                 |                   |
   |             |      | FK tournament_id -> tournaments.id    |                   |
   |             |      | FK manager_id -> users.id             |                   |
   |             |      | UK (tournament_id, name / short_name) |                   |
   |             |      |    college_name, registration_status  |                   |
   |             |      +--+----------------+----------------+--+                   |
   |             |         |                |                |                      |
   |             |         | 1:N (team_id)  | 1:N            | 1:N                  |
   |             |         v CASCADE        | (home/away)    | (team_id)            |
   |             |  +-------------------+   | RESTRICT       | RESTRICT             |
   |             |  |      players      |   |                |                      |
   |             |  +-------------------+   |                |                      |
   |             |  | PK id             |   |                |                      |
   |             |  | FK team_id        |   |                |                      |
   |             |  | UK (team_id,      |   |                |                      |
   |             |  |    jersey_number) |   |                |                      |
   |             |  |    full_name      |   |                |                      |
   |             |  |    is_eligible    |   |                |                      |
   |             |  |    is_captain     |   |                |                      |
   |             |  +---------+---------+   |                |                      |
   |             |            |             |                |                      |
   |             |            | 0..N        |                |                      |
   |             |            | (player_id) |                |                      |
   |             |            | SET NULL    |                |                      |
   |             |            |             v                |                      |
   |             |  +----------------------------------+     |   +---------------+  |
   |             +->|             fixtures             | <---+-- |    venues     |  |
   |                +----------------------------------+  0..N   +---------------+  |
   |                | PK id                            |  venue  | PK id         |  |
   |                | FK tournament_id -> tournaments  |  _id    |    name       |  |
   |                | FK home_team_id, away_team_id    |  SET    |    location   |  |
   |                | FK venue_id, referee_id  <-------+--NULL---+---------------+  |
   |                |    scheduled_time, round, status |         (also users.referee_id)
   |                +----------------+-----------------+
   |                                 |
   |                                 | 1:1 (fixture_id UNIQUE) CASCADE
   |                                 v
   |                +----------------------------------+     +----------------------------------+
   |                |     matches  [3NF CLEANED]       | --> |           score_events           |
   |                +----------------------------------+ 1:N +----------------------------------+
   |                | PK id                            | CAS | PK id                            |
   |                | UK,FK fixture_id -> fixtures.id  | CADE| FK match_id -> matches.id        |
   |                |    home_score, away_score        |     | FK team_id -> teams.id           |
   |                |    match_status, current_minute  |     | FK player_id -> players.id       |
   |                | * Removed winner_team_id/is_draw |     |    event_type, minute_occurred   |
   |                +----------------------------------+     +----------------------------------+
   |
   +--> [1:N tournament_id CASCADE] --> announcements (PK id, FK tournament_id, FK author_id, title, priority)
   |
   +--> [1:N tournament_id CASCADE] --> standings  [3NF CLEANED]
                                        +------------------------------------------+
                                        | PK id                                    |
                                        | FK tournament_id, FK team_id (RESTRICT)  |
                                        | UK (tournament_id, team_id)              |
                                        |    played, won, drawn, lost              |
                                        |    score_for, score_against, points      |
                                        | * Removed goal_difference & form_guide   |
                                        +--------------------+---------------------+
                                                             | 1:N (standing_id) CASCADE
                                                             v
                                        +------------------------------------------+
                                        |   standing_form_results  [1NF CHILD]     |
                                        +------------------------------------------+
                                        | PK id                                    |
                                        | FK standing_id -> standings.id           |
                                        | UK (standing_id, sequence_no)            |
                                        |    result_code ('W', 'D', 'L')           |
                                        +------------------------------------------+
```

---

## 3. Mermaid ER Diagram (GitHub / Mermaid Preview)

```mermaid
erDiagram
    roles {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
    }

    users {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR full_name
        VARCHAR phone
        BIGINT role_id FK
        BOOLEAN active
        DATETIME created_at
        DATETIME updated_at
    }

    sports {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR category
        INT min_squad_size
        INT max_squad_size
        INT match_duration_minutes
        TEXT rules_config
    }

    venues {
        BIGINT id PK
        VARCHAR name
        VARCHAR location
        INT capacity
        VARCHAR status
        VARCHAR facilities
    }

    tournaments {
        BIGINT id PK
        VARCHAR name
        BIGINT sport_id FK
        BIGINT organizer_id FK
        VARCHAR format
        DATE start_date
        DATE end_date
        VARCHAR status
        INT min_teams
        INT max_teams
        TEXT description
        DATETIME created_at
    }

    teams {
        BIGINT id PK
        VARCHAR name "UK with tournament_id"
        VARCHAR short_name "UK with tournament_id"
        VARCHAR college_name
        BIGINT tournament_id FK
        BIGINT manager_id FK "Nullable"
        VARCHAR logo_url
        VARCHAR registration_status
        DATETIME created_at
    }

    players {
        BIGINT id PK
        BIGINT team_id FK
        VARCHAR full_name
        INT jersey_number "UK with team_id"
        VARCHAR position
        VARCHAR student_roll_no
        VARCHAR contact_email
        BOOLEAN is_eligible
        BOOLEAN is_captain
        DATETIME created_at
    }

    fixtures {
        BIGINT id PK
        BIGINT tournament_id FK
        BIGINT home_team_id FK
        BIGINT away_team_id FK
        BIGINT venue_id FK "Nullable"
        BIGINT referee_id FK "Nullable"
        DATETIME scheduled_time
        VARCHAR round_name
        VARCHAR status
    }

    matches {
        BIGINT id PK
        BIGINT fixture_id FK "Unique 1-to-1"
        INT home_score
        INT away_score
        VARCHAR match_status
        INT current_minute
        DATETIME started_at
        DATETIME ended_at
        VARCHAR notes
    }

    score_events {
        BIGINT id PK
        BIGINT match_id FK
        BIGINT team_id FK
        BIGINT player_id FK "Nullable"
        VARCHAR event_type
        INT minute_occurred
        VARCHAR extra_info
        DATETIME created_at
    }

    standings {
        BIGINT id PK
        BIGINT tournament_id FK "UK with team_id"
        BIGINT team_id FK
        INT played
        INT won
        INT drawn
        INT lost
        INT score_for
        INT score_against
        INT points
        DATETIME updated_at
    }

    standing_form_results {
        BIGINT id PK
        BIGINT standing_id FK "UK with sequence_no"
        INT sequence_no
        VARCHAR result_code "W, D, or L"
    }

    announcements {
        BIGINT id PK
        BIGINT tournament_id FK
        VARCHAR title
        TEXT content
        VARCHAR priority
        BIGINT author_id FK
        DATETIME created_at
    }

    roles ||--o{ users : "assigns role"
    sports ||--o{ tournaments : "defines sport"
    users ||--o{ tournaments : "organizes"
    users ||--o{ teams : "manages"
    users ||--o{ fixtures : "referees"
    users ||--o{ announcements : "authors"
    venues ||--o{ fixtures : "hosts"

    tournaments ||--o{ teams : "enrolls"
    tournaments ||--o{ fixtures : "schedules"
    tournaments ||--o{ standings : "tracks"
    tournaments ||--o{ announcements : "publishes"

    teams ||--o{ players : "has squad"
    teams ||--o{ fixtures : "plays home"
    teams ||--o{ fixtures : "plays away"
    teams ||--o{ score_events : "scores event"
    teams ||--o{ standings : "ranks in"

    players |o--o{ score_events : "credits"
    fixtures ||--o| matches : "has 1-to-1 match"
    matches ||--o{ score_events : "records"
    standings ||--o{ standing_form_results : "stores 1NF form"
```

## 4. 3NF Normalization Summary

- **1NF (Atomic Columns):** `V2` extracted `standings.form_guide` into `standing_form_results (id, standing_id, sequence_no, result_code)` so every match result (`W`, `D`, `L`) occupies a single atomic row.
- **2NF (Full Functional Dependency):** All 13 tables use single-column surrogate `BIGINT AUTO_INCREMENT` PKs (`id`), eliminating partial dependencies while enforcing natural composite uniqueness via `UNIQUE` constraints (`(tournament_id, name)`, `(tournament_id, short_name)`, `(team_id, jersey_number)`, `(tournament_id, team_id)`, `(standing_id, sequence_no)`).
- **3NF (No Transitive / Derived Columns):** `V2` removed `matches.winner_team_id`, `matches.is_draw`, and `standings.goal_difference`. These derived values are computed at read time in `MatchResponseMapper` and `StandingEntity.getGoalDifference()`.
- **Referential Integrity (`ON DELETE`):** `RESTRICT` protects historical records (`roles`, `sports`, `organizer_id`, `author_id`, and `V2` team links on `fixtures`, `standings`, `score_events`); `CASCADE` cleans up owned child tables (`teams`, `players`, `fixtures`, `matches`, `score_events`, `standings`, `standing_form_results`, `announcements`); `SET NULL` clears optional assignments (`manager_id`, `venue_id`, `referee_id`, `player_id`).
