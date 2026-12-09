-- SportX Day 21 tournament performance report (MySQL 8.0+).
USE sportx_db;

CREATE OR REPLACE VIEW vw_tournament_performance AS
SELECT
    t.id AS tournament_id,
    t.name AS tournament_name,
    t.status AS tournament_status,
    t.start_date,
    t.end_date,
    (
        SELECT COUNT(*)
        FROM teams AS registered_team
        WHERE registered_team.tournament_id = t.id
          AND registered_team.registration_status = 'APPROVED'
    ) AS total_registered_teams,
    COUNT(DISTINCT m.id) AS total_matches,
    COUNT(DISTINCT CASE WHEN m.status = 'COMPLETED' THEN m.id END) AS completed_matches,
    COUNT(DISTINCT CASE WHEN m.status IN ('UPCOMING', 'LIVE') THEN m.id END) AS pending_matches
FROM tournaments AS t
LEFT JOIN fixtures AS f ON f.tournament_id = t.id
LEFT JOIN matches AS m ON m.fixture_id = f.id
GROUP BY t.id, t.name, t.status, t.start_date, t.end_date;

-- Example:
-- SELECT * FROM vw_tournament_performance ORDER BY start_date, tournament_id;
