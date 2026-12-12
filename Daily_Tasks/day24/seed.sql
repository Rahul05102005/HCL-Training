USE day24_sportx;
START TRANSACTION;

INSERT INTO sport (sport_id, name, code, min_players_per_team, max_players_per_team, match_duration_minutes, scoring_type)
VALUES (1, 'Football', 'FB-11', 11, 25, 90, 'GOALS'),
       (2, 'Basketball', 'BB-5', 5, 15, 40, 'POINTS');

INSERT INTO tournament (tournament_id, sport_id, name, code, format, start_date, end_date,
                        max_teams, points_for_win, points_for_draw, points_for_loss)
VALUES (1, 1, 'Autumn Football Cup', 'AFC26', 'ROUND_ROBIN', '2026-11-01', '2026-11-15', 8, 3, 1, 0),
       (2, 1, 'Winter Football Cup', 'WFC26', 'ROUND_ROBIN', '2026-12-10', '2026-12-20', 8, 3, 1, 0),
       (3, 2, 'New Year Basketball Cup', 'NBC27', 'KNOCKOUT', '2027-01-03', '2027-01-10', 8, 2, 0, 0);

INSERT INTO person (person_id, role_type, name, email)
VALUES (11, 'PLAYER', 'Aarav Menon', 'aarav@sportx.example'),
       (12, 'PLAYER', 'Diya Kapoor', 'diya@sportx.example'),
       (13, 'PLAYER', 'Farhan Ali', 'farhan@sportx.example'),
       (14, 'PLAYER', 'Kavya Sen', 'kavya@sportx.example'),
       (15, 'PLAYER', 'Meera Iyer', 'meera@sportx.example'),
       (16, 'PLAYER', 'Rohan Patel', 'rohan@sportx.example'),
       (21, 'REFEREE', 'Ananya Rao', 'ananya@sportx.example'),
       (22, 'REFEREE', 'Dev Shah', 'dev@sportx.example'),
       (31, 'TEAM_MANAGER', 'Nila Thomas', 'nila@sportx.example'),
       (32, 'TEAM_MANAGER', 'Vikram Joshi', 'vikram@sportx.example');

INSERT INTO team_manager (person_id, college_name)
VALUES (31, 'North College'), (32, 'South College');

INSERT INTO referee (person_id, certification, years_experience, matches_officiated)
VALUES (21, 'National', 6, 2), (22, 'State', 2, 0);

INSERT INTO venue (venue_id, tournament_id, name, location, field_number, capacity)
VALUES (1, 1, 'North Ground', 'Bengaluru', 1, 3000),
       (2, 2, 'South Ground', 'Chennai', 1, 2500);

INSERT INTO team (team_id, tournament_id, manager_id, name, short_name, college_name)
VALUES (1, 1, 31, 'Hawks', 'HAW', 'North College'),
       (2, 1, 32, 'Tigers', 'TIG', 'South College'),
       (3, 2, NULL, 'Falcons', 'FAL', 'East College'),
       (4, 2, NULL, 'Wolves', 'WOL', 'West College');

INSERT INTO player (person_id, team_id, jersey_number, student_id, age, position, eligible)
VALUES (11, 1, 9, 'ST011', 20, 'Forward', TRUE),
       (12, 1, 10, 'ST012', 21, 'Midfielder', TRUE),
       (13, 2, 9, 'ST013', 20, 'Forward', TRUE),
       (14, 2, 4, 'ST014', 19, 'Defender', TRUE),
       (15, 3, 7, 'ST015', 22, 'Forward', TRUE),
       (16, 4, 6, 'ST016', 20, 'Midfielder', TRUE);

INSERT INTO fixture (fixture_id, tournament_id, round_number, home_team_id, away_team_id,
                     venue_id, referee_id, scheduled_time, status)
VALUES (1, 1, 1, 1, 2, 1, 21, '2026-11-05 15:00:00', 'COMPLETED'),
       (2, 1, 2, 2, 1, 1, 21, '2026-11-12 15:00:00', 'COMPLETED'),
       (3, 2, 1, 3, 4, 2, 21, '2026-12-12 15:00:00', 'IN_PROGRESS'),
       (4, 2, 2, 4, 3, NULL, NULL, '2026-12-18 15:00:00', 'SCHEDULED');

INSERT INTO match_record (match_id, fixture_id, status, home_score, away_score, current_minute,
                          started_at, finished_at, winner_team_id)
VALUES (1, 1, 'COMPLETED', 2, 1, 90, '2026-11-05 15:00:00', '2026-11-05 16:30:00', 1),
       (2, 2, 'COMPLETED', 0, 0, 90, '2026-11-12 15:00:00', '2026-11-12 16:30:00', NULL),
       (3, 3, 'LIVE', 1, 0, 35, '2026-12-12 15:00:00', NULL, NULL);

INSERT INTO score_event (score_event_id, match_id, team_id, player_id,
                         event_type, minute_offset, points_awarded)
VALUES (1, 1, 1, 11, 'GOAL', 12, 1),
       (2, 1, 2, 13, 'GOAL', 27, 1),
       (3, 1, 1, 11, 'GOAL', 70, 1),
       (4, 2, 1, 12, 'YELLOW_CARD', 40, 0),
       (5, 3, 3, 15, 'GOAL', 21, 1);

INSERT INTO standing (standing_id, tournament_id, team_id, played, won, drawn, lost,
                      points, goals_for, goals_against, goal_difference, ranking)
VALUES (1, 1, 1, 2, 1, 1, 0, 4, 2, 1, 1, 1),
       (2, 1, 2, 2, 0, 1, 1, 1, 1, 2, -1, 2),
       (3, 2, 3, 0, 0, 0, 0, 0, 0, 0, 0, 1),
       (4, 2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 2);

COMMIT;
