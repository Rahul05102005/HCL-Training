USE day19_sportx;

CREATE OR REPLACE VIEW vw_tournament_match_summary AS
SELECT t.tournament_id, t.name AS tournament_name, f.fixture_id,
       f.round_number, f.scheduled_time, f.status AS fixture_status,
       home.name AS home_team, away.name AS away_team,
       v.name AS venue, p.name AS referee_name,
       m.status AS match_status, m.home_score, m.away_score
FROM fixture AS f
JOIN tournament AS t ON t.tournament_id = f.tournament_id
JOIN team AS home ON home.team_id = f.home_team_id
JOIN team AS away ON away.team_id = f.away_team_id
LEFT JOIN venue AS v ON v.venue_id = f.venue_id
LEFT JOIN referee AS r ON r.person_id = f.referee_id
LEFT JOIN person AS p ON p.person_id = r.person_id
LEFT JOIN match_record AS m ON m.fixture_id = f.fixture_id;

SELECT * FROM vw_tournament_match_summary
WHERE tournament_id = 1 ORDER BY scheduled_time, fixture_id;
