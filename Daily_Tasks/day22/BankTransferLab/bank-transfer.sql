USE day22_bank;

DROP PROCEDURE IF EXISTS day22_transfer;
DELIMITER $$
CREATE PROCEDURE day22_transfer(
    IN p_sender INT, IN p_receiver INT, IN p_amount DECIMAL(12, 2),
    IN p_fail_after_debit BOOLEAN, IN p_try_extra BOOLEAN
)
BEGIN
    DECLARE v_error INT;
    DECLARE v_message TEXT;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        GET DIAGNOSTICS CONDITION 1 v_error = MYSQL_ERRNO, v_message = MESSAGE_TEXT;
        ROLLBACK;
        SELECT 'ROLLED BACK' AS outcome, v_error AS error_code, v_message AS reason;
    END;

    START TRANSACTION;
    IF p_sender IS NULL OR p_receiver IS NULL OR p_sender = p_receiver
       OR p_amount IS NULL OR p_amount <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Provide distinct accounts and a positive amount';
    END IF;

    UPDATE accounts SET balance = balance - p_amount
    WHERE account_id = p_sender AND balance >= p_amount;
    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Sender missing or balance insufficient';
    END IF;

    IF p_fail_after_debit THEN
        SELECT account_id, balance AS balance_before_failure FROM accounts WHERE account_id = p_sender;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Simulated failure before credit';
    END IF;

    UPDATE accounts SET balance = balance + p_amount WHERE account_id = p_receiver;
    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Receiver account missing';
    END IF;

    IF p_try_extra THEN
        SAVEPOINT completed_transfer;
        UPDATE accounts SET balance = balance - 10.00
        WHERE account_id = p_sender AND balance >= 10.00;
        IF ROW_COUNT() <> 1 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient funds for optional transfer';
        END IF;
        UPDATE accounts SET balance = balance + 10.00 WHERE account_id = p_receiver;
        IF ROW_COUNT() <> 1 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Optional transfer receiver missing';
        END IF;
        SELECT account_id, balance AS balance_before_savepoint_rollback
        FROM accounts WHERE account_id IN (p_sender, p_receiver) ORDER BY account_id;
        ROLLBACK TO SAVEPOINT completed_transfer;
    END IF;

    COMMIT;
    SELECT 'COMMITTED' AS outcome;
END$$
DELIMITER ;

SELECT 'Initial balances' AS scenario, account_id, balance FROM accounts ORDER BY account_id;
CALL day22_transfer(1, 2, 100.00, FALSE, FALSE);
SELECT 'A: Successful transfer' AS scenario, account_id, balance FROM accounts ORDER BY account_id;
CALL day22_transfer(1, 2, 50.00, TRUE, FALSE);
SELECT 'B: Forced failure' AS scenario, account_id, balance FROM accounts ORDER BY account_id;
CALL day22_transfer(1, 2, 9999.00, FALSE, FALSE);
SELECT 'C: Insufficient funds' AS scenario, account_id, balance FROM accounts ORDER BY account_id;
CALL day22_transfer(2, 3, 40.00, FALSE, TRUE);
SELECT 'D: Savepoint' AS scenario, account_id, balance FROM accounts ORDER BY account_id;
SELECT SUM(balance) AS total_lab_balance FROM accounts WHERE account_id IN (1, 2, 3);

DROP PROCEDURE day22_transfer;
