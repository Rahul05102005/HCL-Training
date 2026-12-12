# Day 24 test results

I ran the schema, seed, and queries in order on an isolated MySQL Community Server 8.0.43 instance. I also reran the queries on the same seeded database to verify that the venue exercise cleans up after itself.

| Check | Expected | Actual | Status |
| --- | --- | --- | --- |
| Schema | 12 tables and 1 view | 12 tables and 1 view. MySQL reported 12 primary keys, 20 foreign keys, 16 checks, and 14 unique constraints. | PASS |
| Seed | 47 rows, with parents inserted first | sport 2, tournament 3, person 10, team_manager 2, referee 2, venue 2, team 4, player 6, fixture 4, match_record 3, score_event 5, standing 4 | PASS |
| Q1 | Three calendar statuses | Autumn Ended, Winter In progress, New Year Upcoming | PASS |
| Q2 | Six eligible player rows | IDs 11, 12, 13, 14, 15, 16 in order | PASS |
| Q3 | Tournament 3 only | New Year Basketball Cup | PASS |
| Q4 | Four fixtures, including one without assignments or a match | Scores 2–1, 0–0, live 1–0, and NULL. Fixture 4 also had NULL venue and referee. | PASS |
| Q5 | Fixture, match, and completed counts of (2, 2, 2), (2, 1, 0), (0, 0, 0) | All three triples matched. | PASS |
| Q6 | One tournament with more than one match | Autumn Football Cup with two | PASS |
| Q7 | Two scorers and four zero-point rows | Player 11 had 2 events and 2 points, minute average 41.00 and range 12–70. Player 13 had 1 event and 1 point at 27.00. The other four had zero points and NULL minutes. | PASS |
| Q8 | Three assignments, one unused referee, one unassigned fixture | Referee 21 with fixtures 1–3, referee 22 with NULL fixture, and fixture 4 with NULL referee | PASS |
| Q9 | Separate roster and fixture totals with an empty tournament row | Autumn COMPLETED (2 teams, 4 players, 2 fixtures, 2 matches, score 3). Winter IN_PROGRESS (2, 2, 1, 1, 0) and SCHEDULED (2, 2, 1, 0, 0). New Year returned zeros. | PASS |
| Q10 | Retain committed capacity and undo the active flag update. Roll back first delete, then clean up. | Venue 24001 returned capacity 900 and active 1. Counts were 1 after delete rollback and 0 after cleanup, including on rerun. | PASS |
| EXPLAIN | Valid schedule plan with schedule index available | MySQL chose `ix_fixture_schedule`, access type `ref`, estimated rows 2, Extra `Using index`. Both other named reporting indexes were present. | PASS |

## Integrity checks

The intentional failures ran in a separate scratch transaction. MySQL returned these results.

| Operation | Expected | Actual | Status |
| --- | --- | --- | --- |
| Reuse sport ID 1 | Duplicate primary key | 1062, sport.PRIMARY | PASS |
| Reuse tournament code AFC26 | Duplicate unique key | 1062, uq_tournament_code | PASS |
| Set a person's name to NULL | Required-field rejection | 1048 | PASS |
| Set venue capacity to zero | Capacity check violation | 3819, chk_venue_capacity | PASS |
| Change standing 1 to three played matches without another outcome | Played-total check violation | 3819, chk_standing_played_total | PASS |
| Assign team 3 as fixture 1's away team | Cross-tournament reference rejected | 1452, fk_fixture_away_team | PASS |
| Delete sport 1 while it has tournaments | Parent deletion restricted | 1451, fk_tournament_sport | PASS |
| Temporarily delete manager 31 | Keep team 1 and clear its manager. Rollback restores manager 31. | Manager changed to NULL, then returned to 31. | PASS |
