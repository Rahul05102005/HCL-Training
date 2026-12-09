-- Read-only checks to run against sportx_db before applying Day 21 changes.
-- Every returned count should be zero before day21-business-rules.sql is applied.
USE sportx_db;

SELECT 'tournaments.max_teams < 2' AS rule_name, COUNT(*) AS violating_rows
FROM tournaments WHERE max_teams < 2
UNION ALL
SELECT 'negative tournament points', COUNT(*) FROM tournaments
WHERE points_for_win < 0 OR points_for_draw < 0 OR points_for_loss < 0
UNION ALL
SELECT 'venue capacity <= 0', COUNT(*) FROM venues WHERE capacity <= 0
UNION ALL
SELECT 'venue field_number <= 0', COUNT(*) FROM venues WHERE field_number <= 0
UNION ALL
SELECT 'fixture round_number <= 0', COUNT(*) FROM fixtures WHERE round_number <= 0
UNION ALL
SELECT 'negative match minute', COUNT(*) FROM matches WHERE current_minute < 0
UNION ALL
SELECT 'match finish before start', COUNT(*) FROM matches
WHERE started_at IS NOT NULL AND finished_at IS NOT NULL AND finished_at < started_at
UNION ALL
SELECT 'negative score event minute', COUNT(*) FROM score_events WHERE minute_offset < 0
UNION ALL
SELECT 'negative score event points', COUNT(*) FROM score_events WHERE points_awarded < 0
UNION ALL
SELECT 'negative standings totals or nonpositive rank', COUNT(*) FROM standings
WHERE played < 0 OR won < 0 OR drawn < 0 OR lost < 0 OR points < 0
   OR goals_for < 0 OR goals_against < 0 OR fair_play_points < 0 OR ranking <= 0;

-- After applying the scripts, this should return both new indexes in order.
SELECT table_name, index_name, column_name, seq_in_index
FROM information_schema.statistics
WHERE table_schema = DATABASE()
  AND index_name IN ('idx_teams_tournament_registration', 'idx_announcements_tournament_created')
ORDER BY index_name, seq_in_index;

-- After creating the view, this should return each tournament once, including
-- tournaments without teams or fixtures.
SELECT * FROM vw_tournament_performance ORDER BY start_date, tournament_id;
