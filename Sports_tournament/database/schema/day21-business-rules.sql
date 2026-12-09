-- SportX Day 21 business rules for the existing MySQL 8.0+ schema.
-- Run once, after schema.sql and seed.sql. Existing records must satisfy these checks.
USE sportx_db;

ALTER TABLE tournaments
    ADD CONSTRAINT chk_tournaments_capacity
        CHECK (max_teams >= 2),
    ADD CONSTRAINT chk_tournaments_points_nonnegative
        CHECK (points_for_win >= 0 AND points_for_draw >= 0 AND points_for_loss >= 0);

ALTER TABLE venues
    ADD CONSTRAINT chk_venues_positive_capacity
        CHECK (capacity > 0),
    ADD CONSTRAINT chk_venues_positive_field
        CHECK (field_number > 0);

ALTER TABLE fixtures
    ADD CONSTRAINT chk_fixtures_positive_round
        CHECK (round_number > 0);

ALTER TABLE matches
    ADD CONSTRAINT chk_matches_nonnegative_minute
        CHECK (current_minute >= 0),
    ADD CONSTRAINT chk_matches_finish_after_start
        CHECK (started_at IS NULL OR finished_at IS NULL OR finished_at >= started_at);

ALTER TABLE score_events
    ADD CONSTRAINT chk_score_events_nonnegative_minute
        CHECK (minute_offset >= 0),
    ADD CONSTRAINT chk_score_events_nonnegative_points
        CHECK (points_awarded >= 0);

ALTER TABLE standings
    ADD CONSTRAINT chk_standings_nonnegative_totals
        CHECK (played >= 0 AND won >= 0 AND drawn >= 0 AND lost >= 0
               AND points >= 0 AND goals_for >= 0 AND goals_against >= 0
               AND fair_play_points >= 0 AND ranking > 0);

-- Primary keys, foreign keys, mandatory fields, uniqueness rules, defaults,
-- valid dates, scores, ages, jersey numbers, and standing arithmetic already
-- exist in database/schema.sql and are intentionally not redefined here.
