USE day24_sportx;
SET @report_date = '2026-12-12';

SELECT 'Q1. Tournament calendar' AS question;
SELECT t.tournament_id, t.name, s.name AS sport, t.format, t.start_date, t.end_date,
       CASE
           WHEN @report_date < t.start_date THEN 'Upcoming'
           WHEN @report_date > t.end_date THEN 'Ended'
           ELSE 'In progress'
       END AS calendar_status
FROM tournament AS t
JOIN sport AS s ON s.sport_id = t.sport_id
ORDER BY t.start_date, t.tournament_id;

SELECT 'Q2. Registered players' AS question;
SELECT t.name AS tournament, tm.name AS team, p.person_id, pe.name AS player, p.jersey_number
FROM tournament AS t
JOIN team AS tm ON tm.tournament_id = t.tournament_id
JOIN player AS p ON p.team_id = tm.team_id
JOIN person AS pe ON pe.person_id = p.person_id
WHERE p.eligible = TRUE
ORDER BY t.tournament_id, tm.team_id, p.person_id;

SELECT 'Q3. Tournaments without players' AS question;
SELECT t.tournament_id, t.name
FROM tournament AS t
WHERE NOT EXISTS (
    SELECT 1
    FROM team AS tm
    JOIN player AS p ON p.team_id = tm.team_id
    WHERE tm.tournament_id = t.tournament_id
)
ORDER BY t.tournament_id;

SELECT 'Q4. Fixture details' AS question;
SELECT tournament_name, fixture_id, scheduled_time, fixture_status,
       home_team, away_team, venue, referee_name, match_status, home_score, away_score
FROM vw_tournament_match_summary
ORDER BY tournament_id, scheduled_time, fixture_id;

SELECT 'Q5. Fixture and match counts' AS question;
SELECT t.tournament_id, t.name, COUNT(f.fixture_id) AS fixture_count,
       COUNT(m.match_id) AS match_count,
       COUNT(CASE WHEN m.status = 'COMPLETED' THEN 1 END) AS completed_count
FROM tournament AS t
LEFT JOIN fixture AS f ON f.tournament_id = t.tournament_id
LEFT JOIN match_record AS m ON m.fixture_id = f.fixture_id
GROUP BY t.tournament_id, t.name
ORDER BY t.tournament_id;

SELECT 'Q6. Tournaments with more than one recorded match' AS question;
SELECT t.tournament_id, t.name, COUNT(m.match_id) AS match_count
FROM tournament AS t
JOIN fixture AS f ON f.tournament_id = t.tournament_id
JOIN match_record AS m ON m.fixture_id = f.fixture_id
GROUP BY t.tournament_id, t.name
HAVING COUNT(m.match_id) > 1
ORDER BY t.tournament_id;

SELECT 'Q7. Completed-match player scoring' AS question;
WITH completed_scoring AS (
    SELECT e.player_id, e.minute_offset, e.points_awarded
    FROM score_event AS e
    JOIN match_record AS m ON m.match_id = e.match_id
    WHERE m.status = 'COMPLETED' AND e.event_type IN ('GOAL', 'POINT', 'RUN')
)
SELECT p.person_id, pe.name, COUNT(s.player_id) AS scoring_events,
       COALESCE(SUM(s.points_awarded), 0) AS points_scored,
       ROUND(AVG(s.minute_offset), 2) AS average_minute,
       MIN(s.minute_offset) AS first_minute, MAX(s.minute_offset) AS last_minute
FROM player AS p
JOIN person AS pe ON pe.person_id = p.person_id
LEFT JOIN completed_scoring AS s ON s.player_id = p.person_id
GROUP BY p.person_id, pe.name
ORDER BY points_scored DESC, p.person_id;

SELECT 'Q8. Referee assignments including unmatched rows' AS question;
WITH referee_assignments AS (
    SELECT r.person_id AS referee_id, pe.name AS referee_name, f.fixture_id
    FROM fixture AS f
    RIGHT JOIN referee AS r ON r.person_id = f.referee_id
    JOIN person AS pe ON pe.person_id = r.person_id
    UNION ALL
    SELECT r.person_id, NULL, f.fixture_id
    FROM fixture AS f
    LEFT JOIN referee AS r ON r.person_id = f.referee_id
    WHERE r.person_id IS NULL
)
SELECT referee_id, referee_name, fixture_id
FROM referee_assignments
ORDER BY referee_id IS NULL, referee_id, fixture_id;

SELECT 'Q9. Tournament dashboard by fixture status' AS question;
WITH roster_counts AS (
    SELECT tm.tournament_id, COUNT(DISTINCT tm.team_id) AS teams, COUNT(p.person_id) AS players
    FROM team AS tm
    LEFT JOIN player AS p ON p.team_id = tm.team_id
    GROUP BY tm.tournament_id
), fixture_counts AS (
    SELECT f.tournament_id, f.status, COUNT(*) AS fixtures,
           COUNT(m.match_id) AS matches,
           SUM(CASE WHEN m.status = 'COMPLETED' THEN m.home_score + m.away_score ELSE 0 END) AS final_score_total
    FROM fixture AS f
    LEFT JOIN match_record AS m ON m.fixture_id = f.fixture_id
    GROUP BY f.tournament_id, f.status
)
SELECT t.tournament_id, t.name, COALESCE(r.teams, 0) AS teams, COALESCE(r.players, 0) AS players,
       COALESCE(f.status, 'No fixtures') AS fixture_status,
       COALESCE(f.fixtures, 0) AS fixtures, COALESCE(f.matches, 0) AS matches,
       COALESCE(f.final_score_total, 0) AS final_score_total
FROM tournament AS t
LEFT JOIN roster_counts AS r ON r.tournament_id = t.tournament_id
LEFT JOIN fixture_counts AS f ON f.tournament_id = t.tournament_id
ORDER BY t.tournament_id, fixture_status;

SELECT 'Q10. Venue CRUD and transaction safety' AS question;
START TRANSACTION;
INSERT INTO venue (venue_id, tournament_id, name, location, field_number, capacity)
VALUES (24001, 3, 'Practice Court', 'Chennai', 99, 800);
UPDATE venue SET capacity = 900 WHERE venue_id = 24001;
SAVEPOINT after_capacity_update;
UPDATE venue SET active = FALSE WHERE venue_id = 24001;
ROLLBACK TO SAVEPOINT after_capacity_update;
COMMIT;
SELECT venue_id, capacity, active FROM venue WHERE venue_id = 24001;

START TRANSACTION;
DELETE FROM venue WHERE venue_id = 24001;
ROLLBACK;
SELECT COUNT(*) AS rows_after_delete_rollback FROM venue WHERE venue_id = 24001;

START TRANSACTION;
DELETE FROM venue WHERE venue_id = 24001;
COMMIT;
SELECT COUNT(*) AS rows_after_cleanup FROM venue WHERE venue_id = 24001;

EXPLAIN SELECT fixture_id, scheduled_time
FROM fixture
WHERE tournament_id = 2
ORDER BY scheduled_time;
