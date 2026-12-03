# Sports Tournament Management System: Proposed Project ERD

## What exists today

The inspected Core Java module is explicitly in-memory. `TournamentService` owns `InMemoryRepository` instances, which store objects in `ConcurrentHashMap`; there are no SQL schema files, JPA annotations, JDBC configuration, or ORM repositories in the checked-in Sports_tournament files. The repository README describes a broader app and database artifacts, but those referenced backend/schema files are not present in this workspace snapshot. No separate Core DB Entities list was found.

This ERD is a **proposed relational mapping** of fields and associations found in the current Core Java domain classes. It does not mean persistence has been implemented. Java objects, service classes, response records, result records, enums, comparators, and repository interfaces are not all separate database entities. The table mapping uses one `PERSON` supertype plus role subtypes for the actual `Person` hierarchy; lookup enums are represented as constrained values rather than independent tables.

## Mermaid ER diagram

```mermaid
erDiagram
    SPORT ||--o{ TOURNAMENT : configures
    TOURNAMENT ||--o{ TEAM : registers
    TOURNAMENT ||--o{ VENUE : owns
    TEAM_MANAGER o|--o| TEAM : manages
    TEAM ||--o{ PLAYER : roster
    TOURNAMENT ||--o{ FIXTURE : schedules
    TEAM ||--o{ FIXTURE : home_side
    TEAM ||--o{ FIXTURE : away_side
    VENUE o|--o{ FIXTURE : hosts
    REFEREE o|--o{ FIXTURE : assigned
    FIXTURE ||--o| MATCH : realized_as
    MATCH ||--o{ SCORE_EVENT : records
    TEAM ||--o{ SCORE_EVENT : credited_to
    PLAYER o|--o{ SCORE_EVENT : credited_player
    TOURNAMENT ||--o{ STANDING : has_table_row
    TEAM ||--o{ STANDING : earns
    PERSON ||--o| PLAYER : subtype
    PERSON ||--o| REFEREE : subtype
    PERSON ||--o| TEAM_MANAGER : subtype

    SPORT {
        bigint sport_id PK
        string name
        string code UK
        int min_players_per_team
        int max_players_per_team
        int match_duration_minutes
        string scoring_type
    }
    TOURNAMENT {
        bigint tournament_id PK
        bigint sport_id FK
        bigint organiser_id
        string name
        string code UK
        string format
        date start_date
        date end_date
        int max_teams
        int points_for_win
        int points_for_draw
        int points_for_loss
    }
    TEAM {
        bigint team_id PK
        bigint tournament_id FK
        bigint manager_id FK "nullable"
        string name
        string short_name
        string college_name
    }
    PERSON {
        bigint person_id PK
        string role_type
        string name
        string email
        string phone
    }
    PLAYER {
        bigint person_id PK, FK
        bigint team_id FK
        int jersey_number
        string student_id
        int age
        string position
        boolean eligible
    }
    REFEREE {
        bigint person_id PK, FK
        string certification
        int years_experience
        int matches_officiated
    }
    TEAM_MANAGER {
        bigint person_id PK, FK
        string college_name
    }
    VENUE {
        bigint venue_id PK
        bigint tournament_id FK
        string name
        string location
        int field_number
        int capacity
        boolean active
    }
    FIXTURE {
        bigint fixture_id PK
        bigint tournament_id FK
        bigint home_team_id FK
        bigint away_team_id FK
        bigint venue_id FK "nullable"
        bigint referee_id FK "nullable"
        int round_number
        datetime scheduled_time
        string status
    }
    MATCH {
        bigint match_id PK
        bigint fixture_id FK, UK
        string status
        int home_score
        int away_score
        int current_minute
        datetime started_at "nullable"
        datetime finished_at "nullable"
        bigint winner_team_id FK "nullable"
    }
    SCORE_EVENT {
        bigint score_event_id PK
        bigint match_id FK
        bigint team_id FK
        bigint player_id FK "nullable"
        string event_type
        int minute_offset
        int points_awarded
        string description
    }
    STANDING {
        bigint standing_id PK
        bigint tournament_id FK
        bigint team_id FK
        int played
        int won
        int drawn
        int lost
        int points
        int goals_for
        int goals_against
        int goal_difference
        int fair_play_points
        int ranking
    }
```

## Relationship notes and cardinalities

- **Sport–Tournament (1:N):** `Tournament.sport` is required. Proposed FK: `TOURNAMENT.sport_id`.
- **Tournament–Team (1:N):** Teams are registered in one tournament; `Team.tournamentId` is present. Proposed FK: `TEAM.tournament_id`.
- **TeamManager–Team (proposed optional 1:1):** Both classes have a nullable scalar reference to the other (`Team.managerId` and `TeamManager.managedTeamId`), suggesting at most one association on either side. The code does not synchronize or enforce uniqueness for these references. A relational implementation should choose one canonical FK direction and add a unique constraint if the 1:1 rule is intended.
- **Team–Player (1:N):** Player has `teamId` and Team keeps a roster. Proposed FK: `PLAYER.team_id`.
- **Tournament–Fixture (1:N):** Fixture has `tournamentId`; proposed FK in FIXTURE.
- **Team–Fixture:** Each fixture has required home and away teams, represented by two role-specific FKs (`home_team_id`, `away_team_id`). This is not a generic M:N junction: each fixture row directly holds exactly two team roles.
- **Venue/Referee–Fixture (1:N optional assignment):** Fixture may have null venue and referee until assigned. Proposed nullable FKs live in FIXTURE.
- **Fixture–Match (1:0..1):** TournamentService creates one Match for each saved Fixture, using the fixture ID as the match ID. `MATCH.fixture_id` is unique and required. The Core Java class itself does not enforce a database uniqueness constraint.
- **Match–ScoreEvent (1:N):** ScoreEvent has `matchId`; proposed FK in SCORE_EVENT.
- **Team/Player–ScoreEvent (1:N, player optional):** ScoreEvent records a required team ID and an optional Player; proposed FKs are `team_id` and nullable `player_id`.
- **Tournament–Standing and Team–Standing:** Standing has tournament ID and Team reference. The service uses one row per team within a tournament; proposed `UNIQUE(tournament_id, team_id)` implements that rule. These rows resolve the tournament/team association and contain calculated statistics.
- **Person subtypes (1:0..1):** Player, Referee, and TeamManager extend Person and reuse its ID. Proposed subtype PKs are also FKs to PERSON. This mapping is one common relational inheritance strategy; it is not an existing table design.

There is no standalone `MatchResult` table in this mapping: `MatchResult` and its sealed record variants are returned outcome/value objects. `TournamentResponse`, `PlayerStatRecord`, and `StandingRecord` are response/report records, not persisted domain entities. Services and repositories are application components, not tables. `organiserId` has no corresponding organiser entity in this Core Java source, so it is shown as an unvalidated scalar, not a claimed FK. No generic M:N relation is inferred where the source already has role-specific FKs or an association entity.
