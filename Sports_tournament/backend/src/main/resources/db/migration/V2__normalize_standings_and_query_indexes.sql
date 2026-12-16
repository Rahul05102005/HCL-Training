-- Store each form result as a row instead of packing repeated outcomes into standings.form_guide.
CREATE TABLE standing_form_results (
    id BIGINT NOT NULL AUTO_INCREMENT,
    standing_id BIGINT NOT NULL,
    sequence_no INT NOT NULL,
    result_code CHAR(1) NOT NULL,
    CONSTRAINT pk_standing_form_results PRIMARY KEY (id),
    CONSTRAINT uq_standing_form_sequence UNIQUE (standing_id, sequence_no),
    CONSTRAINT fk_standing_form_standing FOREIGN KEY (standing_id)
        REFERENCES standings (id) ON DELETE CASCADE,
    CONSTRAINT chk_standing_form_sequence CHECK (sequence_no > 0),
    CONSTRAINT chk_standing_form_result CHECK (result_code IN ('W', 'D', 'L'))
) ENGINE=InnoDB;

-- Migrate the most recent five outcomes, matching the existing API's form-guide window.
INSERT INTO standing_form_results (standing_id, sequence_no, result_code)
SELECT s.id,
       seq.position,
       SUBSTRING(s.form_guide, GREATEST(1, CHAR_LENGTH(s.form_guide) - 4) + seq.position - 1, 1)
FROM standings s
JOIN (
    SELECT 1 AS position UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL
    SELECT 4 UNION ALL SELECT 5
) seq ON seq.position <= LEAST(CHAR_LENGTH(COALESCE(s.form_guide, '')), 5)
WHERE SUBSTRING(s.form_guide, GREATEST(1, CHAR_LENGTH(s.form_guide) - 4) + seq.position - 1, 1)
      IN ('W', 'D', 'L');

ALTER TABLE standings DROP COLUMN form_guide;

-- Keep result scores as the source of truth; these values are derived from those scores.
ALTER TABLE matches
    DROP FOREIGN KEY fk_matches_winner,
    DROP COLUMN winner_team_id,
    DROP COLUMN is_draw;
DROP INDEX idx_standings_tournament_rank ON standings;
ALTER TABLE standings
    DROP CHECK chk_standings_goal_difference,
    DROP COLUMN goal_difference;
CREATE INDEX idx_standings_tournament_rank ON standings (tournament_id, points DESC, score_for DESC);

-- Backfill nullable legacy values before tightening entity-backed columns.
UPDATE tournaments
SET min_teams = COALESCE(min_teams, 4), max_teams = COALESCE(max_teams, 16),
    created_at = COALESCE(created_at, CURRENT_TIMESTAMP(6));
UPDATE teams SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP(6));
UPDATE players SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP(6));
UPDATE score_events SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP(6));
UPDATE announcements
SET priority = COALESCE(priority, 'NORMAL'), created_at = COALESCE(created_at, CURRENT_TIMESTAMP(6));
UPDATE venues SET status = COALESCE(status, 'AVAILABLE');

ALTER TABLE tournaments
    MODIFY min_teams INT NOT NULL DEFAULT 4,
    MODIFY max_teams INT NOT NULL DEFAULT 16,
    MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);
ALTER TABLE teams MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);
ALTER TABLE players MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);
ALTER TABLE score_events MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);
ALTER TABLE announcements
    MODIFY priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);
ALTER TABLE venues MODIFY status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE';

-- The unique (team_id, jersey_number) index already supports team_id lookups.
DROP INDEX idx_players_team ON players;

-- Supports active/upcoming tournament filters ordered by start date.
CREATE INDEX idx_tournaments_status_start_date ON tournaments (status, start_date);

-- Supports a tournament's team list when sorted by registration time.
CREATE INDEX idx_teams_tournament_created ON teams (tournament_id, created_at);

-- Team deletion must not silently erase fixture and standings history.
ALTER TABLE fixtures
    DROP FOREIGN KEY fk_fixtures_home_team,
    DROP FOREIGN KEY fk_fixtures_away_team;
ALTER TABLE fixtures
    ADD CONSTRAINT fk_fixtures_home_team_restrict FOREIGN KEY (home_team_id)
        REFERENCES teams (id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_fixtures_away_team_restrict FOREIGN KEY (away_team_id)
        REFERENCES teams (id) ON DELETE RESTRICT;

ALTER TABLE standings
    DROP FOREIGN KEY fk_standings_team;
ALTER TABLE standings
    ADD CONSTRAINT fk_standings_team_restrict FOREIGN KEY (team_id)
        REFERENCES teams (id) ON DELETE RESTRICT;

ALTER TABLE score_events
    DROP FOREIGN KEY fk_score_events_team;
ALTER TABLE score_events
    ADD CONSTRAINT fk_score_events_team_restrict FOREIGN KEY (team_id)
        REFERENCES teams (id) ON DELETE RESTRICT;
