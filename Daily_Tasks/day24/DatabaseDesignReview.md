# SportX database design review

Day 24 keeps the twelve Day 19 tables and brings the Day 21 check, indexes, and fixture view into one schema. Tournament status for the assessment is calculated from dates. The database has fixture and match statuses, while tournament has no stored status column.

| Table | Purpose | Primary key and foreign keys |
| --- | --- | --- |
| sport | Rules and squad limits for a sport | PK sport_id |
| tournament | Calendar, format, and points rules | PK tournament_id, FK sport_id |
| person | Common identity and contact details | PK person_id |
| team_manager | Manager-specific details | PK/FK person_id |
| referee | Certification and officials' match counts | PK/FK person_id |
| venue | Tournament ground or court | PK venue_id, FK tournament_id |
| team | Registered team and optional manager | PK team_id, FKs tournament_id and manager_id |
| player | Team roster, student ID, jersey, and eligibility | PK/FK person_id, FK team_id |
| fixture | Scheduled teams, location, and officials | PK fixture_id, FK tournament_id, composite team and venue FKs, optional referee_id FK |
| match_record | Result or current score for one fixture | PK match_id, unique fixture_id FK, optional winner_team_id FK |
| score_event | Scoring and discipline timeline | PK score_event_id, FKs match_id and team_id, optional player via the composite team/player FK |
| standing | Season totals and ranking for one team | PK standing_id, FK tournament_id and composite tournament/team FK |

```mermaid
erDiagram
    SPORT ||--o{ TOURNAMENT : classifies
    PERSON ||--o| TEAM_MANAGER : manages_as
    PERSON ||--o| REFEREE : officiates_as
    PERSON ||--o| PLAYER : plays_as
    TOURNAMENT ||--o{ VENUE : provides
    TOURNAMENT ||--o{ TEAM : registers
    TEAM_MANAGER o|--o| TEAM : manages
    TEAM ||--o{ PLAYER : rosters
    TOURNAMENT ||--o{ FIXTURE : schedules
    TEAM ||--o{ FIXTURE : home_side
    TEAM ||--o{ FIXTURE : away_side
    VENUE o|--o{ FIXTURE : hosts
    REFEREE o|--o{ FIXTURE : assigned_to
    FIXTURE ||--o| MATCH_RECORD : records
    TEAM o|--o{ MATCH_RECORD : wins
    MATCH_RECORD ||--o{ SCORE_EVENT : contains
    TEAM ||--o{ SCORE_EVENT : credited_to
    PLAYER o|--o{ SCORE_EVENT : attributed_to
    TOURNAMENT ||--o{ STANDING : reports
    TEAM ||--o| STANDING : earns
```

## Normalisation

- **1NF.** Each column holds one value. Players, fixtures, and score events have individual rows.
- **2NF.** Relationship-specific data follows the relevant key. For example, the tournament and team pair identifies a standing. Match score details belong to a match row.
- **3NF where applicable.** Sport rules live in sport, common contact details in person, and fixture names appear through joins to tournament, team, venue, and referee. The model retains deliberate redundancy from Day 19. The tournament ID in a standing supports a composite integrity check, while stored standings totals, goal difference, and ranking need to be maintained with match results. These stored values require coordinated writes, as in the Day 22 transaction exercises.

## Integrity and reporting

Keys keep references valid. In a fixture, composite tournament/team and tournament/venue references reject assignments from the wrong tournament. Required fields use NOT NULL, and unique values cover tournament codes, emails, student IDs, and jerseys within a team. Checks cover valid dates, capacity, distinct fixture teams, scores, and the Day 21 played-outcome total. Defaults initialize standing values and mark newly inserted venues active.

A referenced sport is protected by RESTRICT. Deleting a team manager clears the optional manager assignment while keeping the team. Other foreign keys retain InnoDB's restrictive default. The schema leaves cross-table business rules such as tournament capacity, winner membership in a fixture, and role consistency across person subtypes to application or transactional validation.

The tournament index orders start dates within one sport. The two fixture indexes support date-ordered schedules by tournament and by referee. The fixture summary view gives a single place to read those joins and keeps fixtures that have yet to be assigned or played.
