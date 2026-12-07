USE day19_sportx;

-- Counts for the seeded core entities.
SELECT 'sport' AS table_name, COUNT(*) AS row_count FROM sport
UNION ALL SELECT 'tournament', COUNT(*) FROM tournament
UNION ALL SELECT 'team', COUNT(*) FROM team
UNION ALL SELECT 'person', COUNT(*) FROM person
UNION ALL SELECT 'player', COUNT(*) FROM player
UNION ALL SELECT 'referee', COUNT(*) FROM referee
UNION ALL SELECT 'team_manager', COUNT(*) FROM team_manager
UNION ALL SELECT 'venue', COUNT(*) FROM venue
UNION ALL SELECT 'fixture', COUNT(*) FROM fixture
UNION ALL SELECT 'match_record', COUNT(*) FROM match_record
UNION ALL SELECT 'score_event', COUNT(*) FROM score_event
UNION ALL SELECT 'standing', COUNT(*) FROM standing;

-- Example project read: show a tournament's fixtures with teams, venue, and assigned referee.
SELECT t.name AS tournament_name, f.round_number, f.scheduled_time,
       home.name AS home_team, away.name AS away_team, v.name AS venue,
       p.name AS referee
FROM fixture AS f
JOIN tournament AS t ON t.tournament_id = f.tournament_id
JOIN team AS home ON home.team_id = f.home_team_id
JOIN team AS away ON away.team_id = f.away_team_id
LEFT JOIN venue AS v ON v.venue_id = f.venue_id
LEFT JOIN referee AS r ON r.person_id = f.referee_id
LEFT JOIN person AS p ON p.person_id = r.person_id
ORDER BY t.tournament_id, f.scheduled_time
LIMIT 20;

-- Example aggregate: standings with tournament and team names.
SELECT t.name AS tournament_name, tm.name AS team_name, s.played, s.won, s.drawn, s.points, s.ranking
FROM standing AS s
JOIN tournament AS t ON t.tournament_id = s.tournament_id
JOIN team AS tm ON tm.team_id = s.team_id
ORDER BY t.tournament_id, s.ranking;
