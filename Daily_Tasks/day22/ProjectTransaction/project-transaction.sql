USE day19_sportx;

DROP PROCEDURE IF EXISTS day22_register_team;
DELIMITER $$
CREATE PROCEDURE day22_register_team(
    IN p_tournament_id BIGINT, IN p_team_id BIGINT, IN p_standing_id BIGINT,
    IN p_name VARCHAR(120), IN p_short_name VARCHAR(20), IN p_college VARCHAR(120)
)
BEGIN
    DECLARE v_max_teams INT DEFAULT NULL;
    DECLARE v_registered INT;
    DECLARE v_step VARCHAR(40) DEFAULT 'Lock tournament';
    DECLARE v_error INT;
    DECLARE v_message TEXT;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        GET DIAGNOSTICS CONDITION 1 v_error = MYSQL_ERRNO, v_message = MESSAGE_TEXT;
        ROLLBACK;
        SELECT 'ROLLED BACK' AS outcome, v_step AS failed_step,
               v_error AS error_code, v_message AS reason;
    END;

    SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
    START TRANSACTION;
    SELECT max_teams INTO v_max_teams FROM tournament
    WHERE tournament_id = p_tournament_id FOR UPDATE;
    IF v_max_teams IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tournament does not exist';
    END IF;

    SET v_step = 'Check capacity';
    SELECT COUNT(*) INTO v_registered FROM team WHERE tournament_id = p_tournament_id;
    IF v_registered >= v_max_teams THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tournament is full';
    END IF;

    SET v_step = 'Insert team';
    INSERT INTO team (team_id, tournament_id, name, short_name, college_name)
    VALUES (p_team_id, p_tournament_id, p_name, p_short_name, p_college);

    SET v_step = 'Insert initial standing';
    INSERT INTO standing (standing_id, tournament_id, team_id)
    VALUES (p_standing_id, p_tournament_id, p_team_id);

    COMMIT;
    SELECT 'COMMITTED' AS outcome, p_team_id AS registered_team_id;
END$$
DELIMITER ;

SELECT 'Initial' AS stage, t.team_id, t.name, s.standing_id, s.played, s.points
FROM team AS t LEFT JOIN standing AS s
    ON s.tournament_id = t.tournament_id AND s.team_id = t.team_id
WHERE t.tournament_id = 1 ORDER BY t.team_id;

CALL day22_register_team(1, 22001, 22001, 'Day 22 Falcons', 'D22F', 'Practice College');

SELECT 'After commit' AS stage, t.team_id, t.name, s.standing_id, s.played, s.points
FROM team AS t LEFT JOIN standing AS s
    ON s.tournament_id = t.tournament_id AND s.team_id = t.team_id
WHERE t.tournament_id = 1 ORDER BY t.team_id;

-- Standing 1 already exists in the Day 19 seed. The team insert runs first.
CALL day22_register_team(1, 22002, 1, 'Day 22 Owls', 'D22O', 'Practice College');

SELECT 'After rollback' AS stage, t.team_id, t.name, s.standing_id, s.played, s.points
FROM team AS t LEFT JOIN standing AS s
    ON s.tournament_id = t.tournament_id AND s.team_id = t.team_id
WHERE t.tournament_id = 1 ORDER BY t.team_id;
SELECT (SELECT COUNT(*) FROM team WHERE team_id = 22002) AS rolled_back_team_rows,
       (SELECT COUNT(*) FROM standing WHERE team_id = 22002) AS rolled_back_standing_rows;

DROP PROCEDURE day22_register_team;
