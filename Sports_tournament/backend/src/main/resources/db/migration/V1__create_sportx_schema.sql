-- Canonical SportX application schema. Keep table and column names aligned
-- with the JPA entities in com.sportx.backend.entity.

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uq_roles_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE sports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(60) NOT NULL,
    category VARCHAR(40) NOT NULL,
    min_squad_size INT NOT NULL,
    max_squad_size INT NOT NULL,
    match_duration_minutes INT,
    rules_config TEXT,
    CONSTRAINT pk_sports PRIMARY KEY (id),
    CONSTRAINT uq_sports_name UNIQUE (name),
    CONSTRAINT chk_sports_category CHECK (category IN ('TEAM', 'DUAL', 'INDIVIDUAL')),
    CONSTRAINT chk_sports_squad_size CHECK (min_squad_size > 0 AND max_squad_size >= min_squad_size),
    CONSTRAINT chk_sports_duration CHECK (match_duration_minutes IS NULL OR match_duration_minutes > 0)
) ENGINE=InnoDB;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    role_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE venues (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(150) NOT NULL,
    capacity INT,
    status VARCHAR(30) DEFAULT 'AVAILABLE',
    facilities VARCHAR(255),
    CONSTRAINT pk_venues PRIMARY KEY (id),
    CONSTRAINT chk_venues_capacity CHECK (capacity IS NULL OR capacity > 0),
    CONSTRAINT chk_venues_status CHECK (status IS NULL OR status IN ('AVAILABLE', 'UNDER_MAINTENANCE', 'BOOKED'))
) ENGINE=InnoDB;

CREATE TABLE tournaments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    sport_id BIGINT NOT NULL,
    organizer_id BIGINT NOT NULL,
    format VARCHAR(30) NOT NULL DEFAULT 'ROUND_ROBIN',
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'UPCOMING',
    min_teams INT DEFAULT 4,
    max_teams INT DEFAULT 16,
    description TEXT,
    created_at DATETIME(6),
    CONSTRAINT pk_tournaments PRIMARY KEY (id),
    CONSTRAINT fk_tournaments_sport FOREIGN KEY (sport_id) REFERENCES sports (id) ON DELETE RESTRICT,
    CONSTRAINT fk_tournaments_organizer FOREIGN KEY (organizer_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_tournaments_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_tournaments_format CHECK (format IN ('ROUND_ROBIN', 'KNOCKOUT', 'HYBRID')),
    CONSTRAINT chk_tournaments_status CHECK (status IN ('UPCOMING', 'ONGOING', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_tournaments_team_limits CHECK (
        (min_teams IS NULL OR min_teams > 0)
        AND (max_teams IS NULL OR max_teams > 0)
        AND (min_teams IS NULL OR max_teams IS NULL OR max_teams >= min_teams)
    )
) ENGINE=InnoDB;

CREATE TABLE teams (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    short_name VARCHAR(10),
    college_name VARCHAR(150) NOT NULL,
    tournament_id BIGINT NOT NULL,
    manager_id BIGINT,
    logo_url VARCHAR(255),
    registration_status VARCHAR(30) NOT NULL DEFAULT 'APPROVED',
    created_at DATETIME(6),
    CONSTRAINT pk_teams PRIMARY KEY (id),
    CONSTRAINT uq_teams_tournament_name UNIQUE (tournament_id, name),
    CONSTRAINT uq_teams_tournament_short_name UNIQUE (tournament_id, short_name),
    CONSTRAINT fk_teams_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments (id) ON DELETE CASCADE,
    CONSTRAINT fk_teams_manager FOREIGN KEY (manager_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_teams_registration_status CHECK (registration_status IN ('PENDING', 'APPROVED', 'REJECTED'))
) ENGINE=InnoDB;

CREATE TABLE players (
    id BIGINT NOT NULL AUTO_INCREMENT,
    team_id BIGINT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    jersey_number INT,
    position VARCHAR(50),
    student_roll_no VARCHAR(50),
    contact_email VARCHAR(100),
    is_eligible BOOLEAN NOT NULL DEFAULT TRUE,
    is_captain BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6),
    CONSTRAINT pk_players PRIMARY KEY (id),
    CONSTRAINT uq_players_team_jersey UNIQUE (team_id, jersey_number),
    CONSTRAINT fk_players_team FOREIGN KEY (team_id) REFERENCES teams (id) ON DELETE CASCADE,
    CONSTRAINT chk_players_jersey CHECK (jersey_number IS NULL OR jersey_number BETWEEN 1 AND 99)
) ENGINE=InnoDB;

CREATE TABLE fixtures (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tournament_id BIGINT NOT NULL,
    home_team_id BIGINT NOT NULL,
    away_team_id BIGINT NOT NULL,
    venue_id BIGINT,
    referee_id BIGINT,
    scheduled_time DATETIME(6) NOT NULL,
    round_name VARCHAR(50) DEFAULT 'Group Stage',
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    CONSTRAINT pk_fixtures PRIMARY KEY (id),
    CONSTRAINT fk_fixtures_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments (id) ON DELETE CASCADE,
    CONSTRAINT fk_fixtures_home_team FOREIGN KEY (home_team_id) REFERENCES teams (id) ON DELETE CASCADE,
    CONSTRAINT fk_fixtures_away_team FOREIGN KEY (away_team_id) REFERENCES teams (id) ON DELETE CASCADE,
    CONSTRAINT fk_fixtures_venue FOREIGN KEY (venue_id) REFERENCES venues (id) ON DELETE SET NULL,
    CONSTRAINT fk_fixtures_referee FOREIGN KEY (referee_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_fixtures_different_teams CHECK (home_team_id <> away_team_id),
    CONSTRAINT chk_fixtures_status CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'POSTPONED', 'CANCELLED'))
) ENGINE=InnoDB;

CREATE TABLE matches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    fixture_id BIGINT NOT NULL,
    home_score INT NOT NULL DEFAULT 0,
    away_score INT NOT NULL DEFAULT 0,
    match_status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    current_minute INT,
    started_at DATETIME(6),
    ended_at DATETIME(6),
    winner_team_id BIGINT,
    is_draw BOOLEAN NOT NULL DEFAULT FALSE,
    notes VARCHAR(255),
    CONSTRAINT pk_matches PRIMARY KEY (id),
    CONSTRAINT uq_matches_fixture UNIQUE (fixture_id),
    CONSTRAINT fk_matches_fixture FOREIGN KEY (fixture_id) REFERENCES fixtures (id) ON DELETE CASCADE,
    CONSTRAINT fk_matches_winner FOREIGN KEY (winner_team_id) REFERENCES teams (id) ON DELETE SET NULL,
    CONSTRAINT chk_matches_status CHECK (match_status IN ('SCHEDULED', 'LIVE', 'HALF_TIME', 'COMPLETED', 'ABANDONED')),
    CONSTRAINT chk_matches_scores CHECK (home_score >= 0 AND away_score >= 0),
    CONSTRAINT chk_matches_current_minute CHECK (current_minute IS NULL OR current_minute >= 0),
    CONSTRAINT chk_matches_end_time CHECK (started_at IS NULL OR ended_at IS NULL OR ended_at >= started_at)
) ENGINE=InnoDB;

CREATE TABLE score_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    match_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    player_id BIGINT,
    event_type VARCHAR(50) NOT NULL,
    minute_occurred INT,
    extra_info VARCHAR(255),
    created_at DATETIME(6),
    CONSTRAINT pk_score_events PRIMARY KEY (id),
    CONSTRAINT fk_score_events_match FOREIGN KEY (match_id) REFERENCES matches (id) ON DELETE CASCADE,
    CONSTRAINT fk_score_events_team FOREIGN KEY (team_id) REFERENCES teams (id) ON DELETE CASCADE,
    CONSTRAINT fk_score_events_player FOREIGN KEY (player_id) REFERENCES players (id) ON DELETE SET NULL,
    CONSTRAINT chk_score_events_type CHECK (CHAR_LENGTH(TRIM(event_type)) > 0),
    CONSTRAINT chk_score_events_minute CHECK (minute_occurred IS NULL OR minute_occurred >= 0)
) ENGINE=InnoDB;

CREATE TABLE standings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tournament_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    played INT NOT NULL DEFAULT 0,
    won INT NOT NULL DEFAULT 0,
    drawn INT NOT NULL DEFAULT 0,
    lost INT NOT NULL DEFAULT 0,
    score_for INT NOT NULL DEFAULT 0,
    score_against INT NOT NULL DEFAULT 0,
    goal_difference INT NOT NULL DEFAULT 0,
    points INT NOT NULL DEFAULT 0,
    form_guide VARCHAR(20) DEFAULT '',
    updated_at DATETIME(6),
    CONSTRAINT pk_standings PRIMARY KEY (id),
    CONSTRAINT uq_standings_tournament_team UNIQUE (tournament_id, team_id),
    CONSTRAINT fk_standings_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments (id) ON DELETE CASCADE,
    CONSTRAINT fk_standings_team FOREIGN KEY (team_id) REFERENCES teams (id) ON DELETE CASCADE,
    CONSTRAINT chk_standings_nonnegative CHECK (
        played >= 0 AND won >= 0 AND drawn >= 0 AND lost >= 0
        AND score_for >= 0 AND score_against >= 0 AND points >= 0
    ),
    CONSTRAINT chk_standings_results CHECK (played = won + drawn + lost),
    CONSTRAINT chk_standings_goal_difference CHECK (goal_difference = score_for - score_against)
) ENGINE=InnoDB;

CREATE TABLE announcements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tournament_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    priority VARCHAR(30) DEFAULT 'NORMAL',
    author_id BIGINT NOT NULL,
    created_at DATETIME(6),
    CONSTRAINT pk_announcements PRIMARY KEY (id),
    CONSTRAINT fk_announcements_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments (id) ON DELETE CASCADE,
    CONSTRAINT fk_announcements_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_announcements_priority CHECK (priority IS NULL OR priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT'))
) ENGINE=InnoDB;

-- Query indexes used by current repository methods and tournament pages.
CREATE INDEX idx_teams_tournament_registration ON teams (tournament_id, registration_status);
CREATE INDEX idx_fixtures_tournament_scheduled ON fixtures (tournament_id, scheduled_time);
CREATE INDEX idx_fixtures_venue_scheduled ON fixtures (venue_id, scheduled_time);
CREATE INDEX idx_fixtures_home_scheduled ON fixtures (home_team_id, scheduled_time);
CREATE INDEX idx_fixtures_away_scheduled ON fixtures (away_team_id, scheduled_time);
CREATE INDEX idx_matches_status ON matches (match_status);
CREATE INDEX idx_players_team ON players (team_id);
CREATE INDEX idx_announcements_tournament_created ON announcements (tournament_id, created_at);
CREATE INDEX idx_score_events_match ON score_events (match_id, minute_occurred);
CREATE INDEX idx_standings_tournament_rank ON standings (tournament_id, points DESC, goal_difference DESC, score_for DESC);
