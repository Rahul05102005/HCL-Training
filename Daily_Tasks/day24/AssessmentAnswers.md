# Assessment answers

The numbered result headers in [queries.sql](queries.sql) match the ten questions.

| Question | Approach | Expected result from the seed |
| --- | --- | --- |
| 1 | Join sport by ID and derive status with CASE using the fixed report date. | Autumn Ended, Winter In progress, New Year Upcoming. |
| 2 | Follow tournament → team → player → person. Filter by eligibility. | IDs 11, 12, 13, 14, 15, 16 in that order. Jersey 9 is valid on two different teams. |
| 3 | Use NOT EXISTS to check that no team in a tournament has a player. | Tournament 3 only. |
| 4 | Select the fixture summary view. Optional venue, referee, and match details come from left joins. | Fixtures 1 and 2 have final scores of 2–1 and 0–0. Fixture 3 is live at 1–0. Fixture 4 has no assignment or result. |
| 5 | Keep all tournaments with left joins. Count IDs at each level and count completed matches only when the condition is true. | Fixtures, matches, completed by tournament ID are (2, 2, 2), (2, 1, 0), and (0, 0, 0). |
| 6 | Count match records per tournament and filter the groups with HAVING. | Tournament 1 only, with two recorded matches. |
| 7 | Filter completed scoring events before joining to the roster. Aggregate each player's events and leave unknown minutes as NULL. | Player 11 has two points from two events, at minutes 12 and 70, averaging 41. Player 13 has one point at minute 27. The other four players have zero points. |
| 8 | Preserve referees in the right join and append only unmatched fixtures with UNION ALL. | Referee 21 has fixtures 1–3, referee 22 has none, and fixture 4 has no referee. |
| 9 | Summarize rosters and fixtures separately, then join the summaries. | Autumn has 2 teams, 4 players, 2 completed fixtures, 2 matches and a final score total of 3. Winter has 2 teams and 2 players, one live match and one scheduled fixture. New Year has zeros. |
| 10 | Commit a guarded insert and update after undoing the change to the active flag. Roll back the first delete and commit the cleanup. | Venue 24001 reads as capacity 900 and active 1 after commit. Counts after the delete rollback and final cleanup are 1 and 0. EXPLAIN should list the schedule index as a candidate. |
