# SQL checkpoint practice questions

These questions were written for the SportX schema. No official SportX SQL checkpoint questions or rubric were found in the repository.

1. **Tournament calendar.** Show each tournament's name, sport, format, and dates. As of 12 December 2026, classify it as upcoming, in progress, or ended. Sort by start date.
2. **Eligible roster.** List eligible players by tournament and team with their jersey numbers. Sort by tournament, team, and player ID.
3. **Empty rosters.** Find every tournament without a registered player, including tournaments with no teams.
4. **Fixture details.** Use the reporting view to show both teams, the venue, referee, and match result. Keep fixtures that are still waiting for assignments or results.
5. **Tournament workload.** Count fixtures, recorded matches, and completed matches separately for every tournament, including those with zero of each.
6. **Busy tournaments.** Find tournaments with more than one recorded match. Use GROUP BY and HAVING.
7. **Player scoring.** For every player, count scoring events and sum points from completed matches. Show the average, earliest, and latest scoring minute. Keep players with zero points and exclude disciplinary events.
8. **Referee coverage.** List assigned fixtures, referees with no assignments, and fixtures with no referee. Demonstrate RIGHT JOIN and emulate a full outer join in MySQL without duplicating matches.
9. **Tournament dashboard.** For each tournament and fixture status, show teams, players, fixtures, recorded matches, and completed score total. Keep tournaments without fixtures. Avoid multiplying the fixture totals by roster size.
10. **Venue changes.** Insert a practice venue and update its capacity. Use a savepoint to discard a later change to its active flag, then commit. Delete it and roll back that delete to confirm it survives. Commit the cleanup delete and use EXPLAIN on the tournament fixture schedule lookup.
