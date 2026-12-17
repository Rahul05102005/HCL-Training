# SportX team registration

`TournamentService.registerTeam` saves a team and initializes its standing. The Core Java module uses in-memory repositories. This lab is the proposed MySQL implementation for the existing Day 19 database design.

The transaction locks the row in `tournament` and checks `max_teams`, inserts a row in `team`, and creates its zeroed row in `standing`. The Day 19 foreign keys connect these records, the unique keys prevent duplicate team names and short names in the same tournament, and the Day 21 check ensures played matches equal wins, draws, and losses combined. The Day 20 participation report counts registered teams, so committing an incomplete registration would make the reports disagree with each other.

The second call intentionally reuses standing ID 1. The team INSERT has already succeeded when the standing INSERT fails on the primary key. The exception handler rolls back both writes and reports the failed step. The successful call commits both rows together. Foreign keys and checks preserve consistency, row locks protect concurrent capacity checks, and committed records are durable subject to the server's configuration.

Every registration writer must lock the tournament row before counting teams. Under READ COMMITTED, the writer that acquires the lock next counts the previous writer's committed team. Writers for different tournaments can lock different rows. Call this procedure with an idle connection because it owns its transaction. The exercise uses fixed IDs from a clean seed and leaves the successful registration in the scratch database.
