CREATE DATABASE IF NOT EXISTS day24_sportx;
USE day24_sportx;

CREATE TABLE sport (
    sport_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    code VARCHAR(12) NOT NULL,
    min_players_per_team INT NOT NULL,
    max_players_per_team INT NOT NULL,
    match_duration_minutes INT NOT NULL,
    scoring_type VARCHAR(30) NOT NULL,
    PRIMARY KEY (sport_id),
    CONSTRAINT uq_sport_code UNIQUE (code),
    CONSTRAINT chk_sport_player_limits CHECK
        (min_players_per_team > 0 AND max_players_per_team >= min_players_per_team),
    CONSTRAINT chk_sport_duration CHECK (match_duration_minutes > 0)
) ENGINE = InnoDB;

CREATE TABLE tournament (
    tournament_id BIGINT NOT NULL,
    sport_id BIGINT NOT NULL,
    organiser_id BIGINT NULL,
    name VARCHAR(120) NOT NULL,
    code VARCHAR(30) NOT NULL,
    format ENUM('ROUND_ROBIN', 'KNOCKOUT', 'LEAGUE_AND_KNOCKOUT') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    max_teams INT NOT NULL,
    points_for_win INT NOT NULL,
    points_for_draw INT NOT NULL,
    points_for_loss INT NOT NULL,
    PRIMARY KEY (tournament_id),
    CONSTRAINT uq_tournament_code UNIQUE (code),
    CONSTRAINT fk_tournament_sport FOREIGN KEY (sport_id) REFERENCES sport (sport_id) ON DELETE RESTRICT,
    CONSTRAINT chk_tournament_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_tournament_max_teams CHECK (max_teams >= 2),
    INDEX ix_tournament_sport_start (sport_id, start_date)
) ENGINE = InnoDB;

CREATE TABLE person (
    person_id BIGINT NOT NULL,
    role_type ENUM('PLAYER', 'REFEREE', 'TEAM_MANAGER') NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NULL,
    PRIMARY KEY (person_id),
    CONSTRAINT uq_person_email UNIQUE (email)
) ENGINE = InnoDB;

CREATE TABLE team_manager (
    person_id BIGINT NOT NULL,
    college_name VARCHAR(120) NOT NULL,
    PRIMARY KEY (person_id),
    CONSTRAINT fk_manager_person FOREIGN KEY (person_id) REFERENCES person (person_id)
) ENGINE = InnoDB;

CREATE TABLE referee (
    person_id BIGINT NOT NULL,
    certification VARCHAR(60) NOT NULL,
    years_experience INT NOT NULL,
    matches_officiated INT NOT NULL DEFAULT 0,
    PRIMARY KEY (person_id),
    CONSTRAINT fk_referee_person FOREIGN KEY (person_id) REFERENCES person (person_id),
    CONSTRAINT chk_referee_experience CHECK (years_experience >= 0),
    CONSTRAINT chk_referee_matches CHECK (matches_officiated >= 0)
) ENGINE = InnoDB;

CREATE TABLE venue (
    venue_id BIGINT NOT NULL,
    tournament_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(150) NOT NULL,
    field_number INT NOT NULL,
    capacity INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (venue_id),
    CONSTRAINT uq_venue_field UNIQUE (tournament_id, field_number),
    CONSTRAINT uq_venue_tournament_id UNIQUE (tournament_id, venue_id),
    CONSTRAINT fk_venue_tournament FOREIGN KEY (tournament_id) REFERENCES tournament (tournament_id),
    CONSTRAINT chk_venue_capacity CHECK (capacity > 0)
) ENGINE = InnoDB;

CREATE TABLE team (
    team_id BIGINT NOT NULL,
    tournament_id BIGINT NOT NULL,
    manager_id BIGINT NULL,
    name VARCHAR(120) NOT NULL,
    short_name VARCHAR(20) NOT NULL,
    college_name VARCHAR(120) NOT NULL,
    PRIMARY KEY (team_id),
    CONSTRAINT uq_team_tournament_name UNIQUE (tournament_id, name),
    CONSTRAINT uq_team_tournament_short UNIQUE (tournament_id, short_name),
    CONSTRAINT uq_team_tournament_id UNIQUE (tournament_id, team_id),
    CONSTRAINT uq_team_manager UNIQUE (manager_id),
    CONSTRAINT fk_team_tournament FOREIGN KEY (tournament_id) REFERENCES tournament (tournament_id),
    CONSTRAINT fk_team_manager FOREIGN KEY (manager_id) REFERENCES team_manager (person_id) ON DELETE SET NULL
) ENGINE = InnoDB;

CREATE TABLE player (
    person_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    jersey_number INT NOT NULL,
    student_id VARCHAR(40) NOT NULL,
    age INT NOT NULL,
    position VARCHAR(50) NOT NULL,
    eligible BOOLEAN NOT NULL,
    PRIMARY KEY (person_id),
    CONSTRAINT uq_player_student UNIQUE (student_id),
    CONSTRAINT uq_player_team_jersey UNIQUE (team_id, jersey_number),
    CONSTRAINT uq_player_team_person UNIQUE (team_id, person_id),
    CONSTRAINT fk_player_person FOREIGN KEY (person_id) REFERENCES person (person_id),
    CONSTRAINT fk_player_team FOREIGN KEY (team_id) REFERENCES team (team_id),
    CONSTRAINT chk_player_age CHECK (age >= 0),
    CONSTRAINT chk_player_jersey CHECK (jersey_number > 0)
) ENGINE = InnoDB;

CREATE TABLE fixture (
    fixture_id BIGINT NOT NULL,
    tournament_id BIGINT NOT NULL,
    round_number INT NOT NULL,
    home_team_id BIGINT NOT NULL,
    away_team_id BIGINT NOT NULL,
    venue_id BIGINT NULL,
    referee_id BIGINT NULL,
    scheduled_time DATETIME NOT NULL,
    status ENUM('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'POSTPONED', 'CANCELLED') NOT NULL,
    PRIMARY KEY (fixture_id),
    CONSTRAINT fk_fixture_tournament FOREIGN KEY (tournament_id) REFERENCES tournament (tournament_id),
    CONSTRAINT fk_fixture_home_team FOREIGN KEY (tournament_id, home_team_id)
        REFERENCES team (tournament_id, team_id),
    CONSTRAINT fk_fixture_away_team FOREIGN KEY (tournament_id, away_team_id)
        REFERENCES team (tournament_id, team_id),
    CONSTRAINT fk_fixture_venue FOREIGN KEY (tournament_id, venue_id)
        REFERENCES venue (tournament_id, venue_id),
    CONSTRAINT fk_fixture_referee FOREIGN KEY (referee_id) REFERENCES referee (person_id),
    CONSTRAINT chk_fixture_distinct_teams CHECK (home_team_id <> away_team_id),
    CONSTRAINT chk_fixture_round CHECK (round_number > 0),
    INDEX ix_fixture_schedule (tournament_id, scheduled_time),
    INDEX ix_fixture_referee_schedule (referee_id, scheduled_time)
) ENGINE = InnoDB;

CREATE TABLE match_record (
    match_id BIGINT NOT NULL,
    fixture_id BIGINT NOT NULL,
    status ENUM('UPCOMING', 'LIVE', 'COMPLETED', 'ABANDONED') NOT NULL,
    home_score INT NOT NULL DEFAULT 0,
    away_score INT NOT NULL DEFAULT 0,
    current_minute INT NOT NULL DEFAULT 0,
    started_at DATETIME NULL,
    finished_at DATETIME NULL,
    winner_team_id BIGINT NULL,
    PRIMARY KEY (match_id),
    CONSTRAINT uq_match_fixture UNIQUE (fixture_id),
    CONSTRAINT fk_match_fixture FOREIGN KEY (fixture_id) REFERENCES fixture (fixture_id),
    CONSTRAINT fk_match_winner FOREIGN KEY (winner_team_id) REFERENCES team (team_id),
    CONSTRAINT chk_match_scores CHECK (home_score >= 0 AND away_score >= 0),
    CONSTRAINT chk_match_minute CHECK (current_minute >= 0)
) ENGINE = InnoDB;

CREATE TABLE score_event (
    score_event_id BIGINT NOT NULL,
    match_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    player_id BIGINT NULL,
    event_type ENUM('GOAL', 'POINT', 'RUN', 'WICKET', 'FOUL', 'YELLOW_CARD', 'RED_CARD', 'SUBSTITUTION') NOT NULL,
    minute_offset INT NOT NULL,
    points_awarded INT NOT NULL,
    description VARCHAR(500) NOT NULL DEFAULT '',
    PRIMARY KEY (score_event_id),
    CONSTRAINT fk_event_match FOREIGN KEY (match_id) REFERENCES match_record (match_id),
    CONSTRAINT fk_event_team FOREIGN KEY (team_id) REFERENCES team (team_id),
    CONSTRAINT fk_event_player_team FOREIGN KEY (team_id, player_id)
        REFERENCES player (team_id, person_id),
    CONSTRAINT chk_event_minute CHECK (minute_offset >= 0)
) ENGINE = InnoDB;

CREATE TABLE standing (
    standing_id BIGINT NOT NULL,
    tournament_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    played INT NOT NULL DEFAULT 0,
    won INT NOT NULL DEFAULT 0,
    drawn INT NOT NULL DEFAULT 0,
    lost INT NOT NULL DEFAULT 0,
    points INT NOT NULL DEFAULT 0,
    goals_for INT NOT NULL DEFAULT 0,
    goals_against INT NOT NULL DEFAULT 0,
    goal_difference INT NOT NULL DEFAULT 0,
    fair_play_points INT NOT NULL DEFAULT 100,
    ranking INT NOT NULL DEFAULT 1,
    PRIMARY KEY (standing_id),
    CONSTRAINT uq_standing_tournament_team UNIQUE (tournament_id, team_id),
    CONSTRAINT fk_standing_tournament FOREIGN KEY (tournament_id) REFERENCES tournament (tournament_id),
    CONSTRAINT fk_standing_tournament_team FOREIGN KEY (tournament_id, team_id)
        REFERENCES team (tournament_id, team_id),
    CONSTRAINT chk_standing_counts CHECK (played >= 0 AND won >= 0 AND drawn >= 0 AND lost >= 0),
    CONSTRAINT chk_standing_played_total CHECK (played = won + drawn + lost)
) ENGINE = InnoDB;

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
