USE day19_sportx;

-- Report 1: Participation by tournament. DISTINCT protects team/player counts from roster join multiplication.
SELECT t.tournament_id, t.name AS tournament_name,
       COUNT(DISTINCT tm.team_id) AS team_count,
       COUNT(DISTINCT p.person_id) AS player_count
FROM tournament AS t
LEFT JOIN team AS tm ON tm.tournament_id = t.tournament_id
LEFT JOIN player AS p ON p.team_id = tm.team_id
GROUP BY t.tournament_id, t.name
ORDER BY t.tournament_id;

-- Report 2: Match scorelines with tournament, fixture teams, and optional winner.
SELECT t.name AS tournament_name, f.fixture_id, f.round_number, f.scheduled_time,
       home.name AS home_team, m.home_score, m.away_score, away.name AS away_team,
       m.status AS match_status, winner.name AS winner
FROM fixture AS f
JOIN tournament AS t ON t.tournament_id = f.tournament_id
JOIN team AS home ON home.team_id = f.home_team_id
JOIN team AS away ON away.team_id = f.away_team_id
LEFT JOIN match_record AS m ON m.fixture_id = f.fixture_id
LEFT JOIN team AS winner ON winner.team_id = m.winner_team_id
ORDER BY t.tournament_id, f.scheduled_time;

-- Report 3: Player scoring contribution. One row per player; only score events are aggregated.
SELECT t.tournament_id, t.name AS tournament_name,
       p.person_id AS player_id, person.name AS player_name, tm.name AS team_name,
       COUNT(se.score_event_id) AS scoring_events,
       COALESCE(SUM(se.points_awarded), 0) AS points_awarded,
       AVG(se.minute_offset) AS average_scoring_minute
FROM tournament AS t
JOIN team AS tm ON tm.tournament_id = t.tournament_id
JOIN player AS p ON p.team_id = tm.team_id
JOIN person ON person.person_id = p.person_id
LEFT JOIN (
    SELECT se.score_event_id, se.player_id, se.points_awarded, se.minute_offset, f.tournament_id
    FROM score_event AS se
    JOIN match_record AS m ON m.match_id = se.match_id
    JOIN fixture AS f ON f.fixture_id = m.fixture_id
    WHERE se.event_type IN ('GOAL', 'POINT', 'RUN')
) AS se ON se.player_id = p.person_id AND se.tournament_id = t.tournament_id
GROUP BY t.tournament_id, t.name, p.person_id, person.name, tm.name
ORDER BY t.tournament_id, points_awarded DESC, player_name;

-- Report 4: Referee workload; COUNT DISTINCT prevents duplicate assignment counts if the report is extended with match detail.
SELECT r.person_id AS referee_id, person.name AS referee_name,
       COUNT(DISTINCT f.fixture_id) AS assigned_fixtures,
       COUNT(DISTINCT m.match_id) AS matches_recorded
FROM referee AS r
JOIN person ON person.person_id = r.person_id
LEFT JOIN fixture AS f ON f.referee_id = r.person_id
LEFT JOIN match_record AS m ON m.fixture_id = f.fixture_id
GROUP BY r.person_id, person.name
ORDER BY assigned_fixtures DESC, referee_name;

-- Report 5: Tournament activity and scoring. Fixture-to-match is one-to-zero/one in the project schema.
SELECT t.tournament_id, t.name AS tournament_name,
       COUNT(DISTINCT f.fixture_id) AS fixture_count,
       COUNT(DISTINCT m.match_id) AS recorded_match_count,
       COALESCE(SUM(m.home_score + m.away_score), 0) AS total_goals_or_points,
       AVG(CASE WHEN m.match_id IS NOT NULL THEN m.home_score + m.away_score END) AS average_score_per_match
FROM tournament AS t
LEFT JOIN fixture AS f ON f.tournament_id = t.tournament_id
LEFT JOIN match_record AS m ON m.fixture_id = f.fixture_id
GROUP BY t.tournament_id, t.name
HAVING COUNT(DISTINCT f.fixture_id) > 0
ORDER BY total_goals_or_points DESC, t.tournament_id;
