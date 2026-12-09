USE day19_sportx;

-- Every played match contributes exactly one win, draw, or loss for the team.
ALTER TABLE standing
    ADD CONSTRAINT chk_standing_played_total CHECK (played = won + drawn + lost);

START TRANSACTION;
INSERT INTO standing (standing_id, tournament_id, team_id, played, won)
VALUES (21001, 1, 1, 1, 1)
ON DUPLICATE KEY UPDATE played = 1, won = 1, drawn = 0, lost = 0;
SELECT played, won, drawn, lost FROM standing WHERE tournament_id = 1 AND team_id = 1;
-- Expected error 3819: two played matches cannot have just one outcome.
UPDATE standing SET played = 2 WHERE tournament_id = 1 AND team_id = 1;
ROLLBACK;
