-- Requires the clean schema from schema.sql and MySQL 8.0.16+ (recursive CTEs and enforced CHECK constraints).
USE day19_sportx;

INSERT INTO sport
    (sport_id, name, code, min_players_per_team, max_players_per_team, match_duration_minutes, scoring_type)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
SELECT n,
    CASE n
        WHEN 1 THEN 'Football' WHEN 2 THEN 'Cricket' WHEN 3 THEN 'Basketball'
        WHEN 4 THEN 'Volleyball' WHEN 5 THEN 'Hockey' WHEN 6 THEN 'Badminton'
        WHEN 7 THEN 'Tennis' WHEN 8 THEN 'Table Tennis' WHEN 9 THEN 'Handball'
        WHEN 10 THEN 'Rugby' WHEN 11 THEN 'Baseball' WHEN 12 THEN 'Softball'
        WHEN 13 THEN 'Kabaddi' WHEN 14 THEN 'Kho Kho' WHEN 15 THEN 'Athletics'
        WHEN 16 THEN 'Swimming' WHEN 17 THEN 'Chess' WHEN 18 THEN 'Futsal'
        WHEN 19 THEN 'Throwball' ELSE 'Netball' END,
    CONCAT('SP', LPAD(n, 2, '0')),
    CASE WHEN n = 17 THEN 1 WHEN n IN (6, 7, 8) THEN 1 ELSE 5 END,
    CASE WHEN n = 17 THEN 1 WHEN n IN (6, 7, 8) THEN 2 ELSE 25 END,
    CASE WHEN n IN (6, 7, 8, 17) THEN 60 ELSE 90 END,
    CASE WHEN n = 2 THEN 'RUNS' WHEN n = 3 THEN 'POINTS' ELSE 'GOALS' END
FROM seq;

INSERT INTO tournament
    (tournament_id, sport_id, organiser_id, name, code, format, start_date, end_date,
     max_teams, points_for_win, points_for_draw, points_for_loss)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
SELECT n, MOD(n - 1, 5) + 1, NULL,
    CONCAT('Inter-College ', ELT(MOD(n - 1, 4) + 1, 'Autumn', 'Winter', 'Spring', 'Summer'), ' Cup ', LPAD(n, 2, '0')),
    CONCAT('IC-', LPAD(n, 4, '0')),
    ELT(MOD(n - 1, 3) + 1, 'ROUND_ROBIN', 'KNOCKOUT', 'LEAGUE_AND_KNOCKOUT'),
    DATE_ADD('2027-01-01', INTERVAL (n - 1) * 14 DAY),
    DATE_ADD('2027-01-08', INTERVAL (n - 1) * 14 DAY),
    16, 3, 1, 0
FROM seq;

INSERT INTO person (person_id, role_type, name, email, phone)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 80
)
SELECT CASE WHEN n <= 40 THEN 1000 + n WHEN n <= 60 THEN 2000 + n - 40 ELSE 3000 + n - 60 END,
    CASE WHEN n <= 40 THEN 'PLAYER' WHEN n <= 60 THEN 'REFEREE' ELSE 'TEAM_MANAGER' END,
    CONCAT(
        CASE WHEN n <= 40 THEN 'Player' WHEN n <= 60 THEN 'Referee' ELSE 'Manager' END,
        ' ', LPAD(CASE WHEN n <= 40 THEN n WHEN n <= 60 THEN n - 40 ELSE n - 60 END, 2, '0')),
    CONCAT('sportx.person', LPAD(n, 3, '0'), '@example.edu'),
    CASE WHEN MOD(n, 4) = 0 THEN NULL ELSE CONCAT('+91-90000', LPAD(n, 5, '0')) END
FROM seq;

INSERT INTO team_manager (person_id, college_name)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
SELECT 3000 + n, CONCAT('College ', LPAD(n, 2, '0')) FROM seq;

INSERT INTO referee (person_id, certification, years_experience, matches_officiated)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
SELECT 2000 + n, ELT(MOD(n - 1, 3) + 1, 'State', 'National', 'Federation'), MOD(n, 16), n * 3
FROM seq;

INSERT INTO venue (venue_id, tournament_id, name, location, field_number, capacity, active)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
SELECT n, n, CONCAT('SportX Arena ', LPAD(n, 2, '0')),
    ELT(MOD(n - 1, 5) + 1, 'Bengaluru', 'Chennai', 'Mumbai', 'Pune', 'Hyderabad'),
    1, 2500 + (n * 100), TRUE
FROM seq;

INSERT INTO team (team_id, tournament_id, manager_id, name, short_name, college_name)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 40
)
SELECT n, FLOOR((n + 1) / 2),
    CASE WHEN MOD(n, 2) = 1 THEN 3000 + FLOOR((n + 1) / 2) ELSE NULL END,
    CONCAT('College ', LPAD(FLOOR((n + 1) / 2), 2, '0'), ' ',
        CASE WHEN MOD(n, 2) = 1 THEN 'Hawks' ELSE 'Tigers' END),
    CONCAT('T', LPAD(n, 3, '0')),
    CONCAT('College ', LPAD(FLOOR((n + 1) / 2), 2, '0'))
FROM seq;

INSERT INTO player (person_id, team_id, jersey_number, student_id, age, position, eligible)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 40
)
SELECT 1000 + n, n, 10 + MOD(n, 20), CONCAT('STU-', LPAD(n, 4, '0')),
    18 + MOD(n, 8), ELT(MOD(n - 1, 5) + 1, 'Forward', 'Midfielder', 'Defender', 'Goalkeeper', 'All-rounder'),
    TRUE
FROM seq;

INSERT INTO fixture
    (fixture_id, tournament_id, round_number, home_team_id, away_team_id, venue_id, referee_id, scheduled_time, status)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
SELECT n, n, 1, (n * 2) - 1, n * 2, n, 2000 + n,
    TIMESTAMP(DATE_ADD('2027-01-03', INTERVAL (n - 1) * 14 DAY), '15:00:00'), 'COMPLETED'
FROM seq;

INSERT INTO match_record
    (match_id, fixture_id, status, home_score, away_score, current_minute, started_at, finished_at, winner_team_id)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
SELECT n, n, 'COMPLETED', 1, 1, 90,
    TIMESTAMP(DATE_ADD('2027-01-03', INTERVAL (n - 1) * 14 DAY), '15:00:00'),
    TIMESTAMP(DATE_ADD('2027-01-03', INTERVAL (n - 1) * 14 DAY), '16:30:00'), NULL
FROM seq;

INSERT INTO score_event
    (score_event_id, match_id, team_id, player_id, event_type, minute_offset, points_awarded, description)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 40
)
SELECT n, FLOOR((n + 1) / 2),
    CASE WHEN MOD(n, 2) = 1 THEN (FLOOR((n + 1) / 2) * 2) - 1 ELSE FLOOR((n + 1) / 2) * 2 END,
    1000 + CASE WHEN MOD(n, 2) = 1 THEN (FLOOR((n + 1) / 2) * 2) - 1 ELSE FLOOR((n + 1) / 2) * 2 END,
    'GOAL', CASE WHEN MOD(n, 2) = 1 THEN 20 ELSE 70 END, 1,
    CASE WHEN MOD(n, 2) = 1 THEN 'Opening goal' ELSE 'Equalizing goal' END
FROM seq;

INSERT INTO standing
    (standing_id, tournament_id, team_id, played, won, drawn, lost, points, goals_for,
     goals_against, goal_difference, fair_play_points, ranking)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 40
)
SELECT n, FLOOR((n + 1) / 2), n, 1, 0, 1, 0, 1, 1, 1, 0, 100,
    CASE WHEN MOD(n, 2) = 1 THEN 1 ELSE 2 END
FROM seq;
