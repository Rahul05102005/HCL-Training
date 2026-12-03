# SportX Database Design Explanation

## Purpose and current persistence

The proposed schema would persist sports, tournaments, teams and rosters, schedules, matches, score events, and standings. In the current Core Java module, these are in-memory objects stored through generic `InMemoryRepository` instances. The checked-in project does not include the database schema/configuration referenced by the high-level `Sports_tournament/README.md`, so this document describes a design proposal rather than an implemented database.

## Entity and key mapping

| Proposed table | Source class/fields | Primary key choice |
|---|---|---|
| SPORT | `Sport` | `sport_id`, inherited `BaseEntity.id` |
| TOURNAMENT | `Tournament` | `tournament_id`, inherited ID |
| TEAM | `Team` | `team_id`, inherited ID |
| PERSON | `Person` common name/email/phone | `person_id`, inherited ID shared with subtype |
| PLAYER | `Player` role fields | `person_id`, same identity as PERSON |
| REFEREE | `Referee` role fields | `person_id`, same identity as PERSON |
| TEAM_MANAGER | `TeamManager` role fields | `person_id`, same identity as PERSON |
| VENUE | `Venue` | `venue_id`, inherited ID |
| FIXTURE | `Fixture` | `fixture_id`, inherited ID |
| MATCH | `Match` | `match_id`, inherited ID; fixture FK unique because the service creates one Match per Fixture |
| SCORE_EVENT | `ScoreEvent` | `score_event_id`, inherited ID |
| STANDING | `Standing` | `standing_id`, inherited ID; additionally unique tournament/team pair |

The core's inherited IDs are `Long` and are assigned by in-memory repositories when absent, making generated numeric PKs a natural proposed key. Sport code and tournament code are reasonable candidate keys if the application guarantees uniqueness; the code does not enforce that constraint today. Team short name, jersey number, and event role should only be constrained after confirming full uniqueness scope.

## Foreign keys and cardinality

The proposed FKs are: Tournament→Sport; Team→Tournament and optional TeamManager; Player→Team and Person; role records→Person; Venue→Tournament (the class has `tournamentId`); Fixture→Tournament, home Team, away Team, optional Venue and Referee; Match→Fixture and optional winner Team; ScoreEvent→Match, Team, and optional Player; Standing→Tournament and Team.

These implement the source's object references and ID fields. Tournament to Team, Tournament to Fixture, Team to Player, Match to ScoreEvent, and Faculty-like resource assignments are one-to-many. Students/teams to courses/fixtures can be conceptually many-to-many in other contexts, but here a fixture has two explicit team roles. The tournament/team statistics association is represented by `STANDING`, which is the association row and carries ranking data. No extra junction table is needed for home/away slots.

The relationship from manager to team is ambiguous: both classes carry a nullable scalar link field, and neither imposes uniqueness or synchronization. The ERD shows an optional 1:1 association as the conservative reading of those fields, but a real implementation should select one canonical FK direction and enforce it with a unique constraint if that is the intended rule.

## Avoiding duplicates and supporting consistency

The proposed design keeps sport details once in SPORT, shared person contact details once in PERSON, and match events in child rows. FKs prevent references to missing records; `NOT NULL` is appropriate for required references such as tournament sport and fixture teams, while venue/referee/player references are nullable in the current model. A unique `(tournament_id, team_id)` constraint avoids duplicate standings for the same team/tournament. A unique Match fixture FK follows current service construction. Unique codes/emails should only be added if product rules confirm them.

## Assumptions and unresolved points

- There is no checked-in relational DB schema/configuration or Core DB Entities list; this ERD is proposed from Core Java source.
- `organiserId` has no corresponding organiser class or repository here, so it is not modeled as a foreign key.
- Tournament also holds in-memory collections/maps for teams, fixtures, and standings. The ERD uses the explicit IDs/references and relation behavior in the classes/services.
- Manager associations are not kept consistently by both sides; multiplicity needs a product decision.
- The `Person` hierarchy can be mapped with a shared PERSON table and subtype tables, but other inheritance mappings are possible.
- `STANDING` values are recalculated from results; a production schema may derive some columns instead of storing them, but the current class stores them.
- Enums such as status, format, and event type can be constrained strings or lookup tables; this proposal keeps them as constrained scalar attributes.
