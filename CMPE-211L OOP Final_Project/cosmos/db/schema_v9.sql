USE cosmos;
-- Phase 9: views, functions, procedures, triggers.
-- Run this script in the mysql client or Workbench (it uses DELIMITER, which JDBC does not understand).

-- ===== Audit table for the observation triggers (no FK on purpose: audit rows must survive deletes) =====
CREATE TABLE IF NOT EXISTS observation_audit (
  audit_id INT AUTO_INCREMENT PRIMARY KEY,
  observation_id INT NOT NULL,
  session_id INT NOT NULL,
  object_id INT NOT NULL,
  action ENUM('UPDATE','DELETE') NOT NULL,
  old_rating TINYINT NOT NULL,
  old_notes VARCHAR(255) NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ===== Views =====
CREATE OR REPLACE VIEW v_never_observed AS
SELECT u.id AS user_id, o.id AS object_id, o.name, o.type, o.magnitude
FROM users u CROSS JOIN sky_objects o
WHERE NOT EXISTS (
  SELECT 1 FROM observations ob JOIN observation_sessions s ON s.id = ob.session_id
  WHERE ob.object_id = o.id AND s.user_id = u.id);

CREATE OR REPLACE VIEW v_best_sessions AS
SELECT s.id AS session_id, s.user_id, s.started_at, l.name AS location_name,
       ROUND(AVG(r.bortle_class), 1) AS avg_bortle, COUNT(DISTINCT ob.id) AS objects_seen
FROM observation_sessions s
JOIN locations l ON l.id = s.location_id
LEFT JOIN sky_quality_readings r ON r.location_id = l.id
LEFT JOIN observations ob ON ob.session_id = s.id
GROUP BY s.id, s.user_id, s.started_at, l.name;

CREATE OR REPLACE VIEW v_variable_star_latest AS
SELECT e.user_id, o.name AS star, e.observed_at, e.magnitude_estimate
FROM variable_star_estimates e JOIN sky_objects o ON o.id = e.object_id
WHERE e.observed_at = (SELECT MAX(e2.observed_at) FROM variable_star_estimates e2
                       WHERE e2.user_id = e.user_id AND e2.object_id = e.object_id);

CREATE OR REPLACE VIEW v_club_attendance AS
SELECT c.name AS club, u.username, COUNT(DISTINCT a.event_id) AS events_attended, COUNT(DISTINCT e.id) AS events_held
FROM club_members m
JOIN clubs c ON c.id = m.club_id
JOIN users u ON u.id = m.user_id
LEFT JOIN club_events e ON e.club_id = m.club_id
LEFT JOIN event_attendance a ON a.event_id = e.id AND a.user_id = m.user_id
GROUP BY c.name, u.username;

CREATE OR REPLACE VIEW v_overdue_loans AS
SELECT l.id AS loan_id, c.name AS club, e.name AS equipment, u.username AS borrower,
       l.due_on, DATEDIFF(CURDATE(), l.due_on) AS days_overdue
FROM equipment_loans l
JOIN clubs c ON c.id = l.club_id
JOIN equipment e ON e.id = l.equipment_id
JOIN users u ON u.id = l.borrower_id
WHERE l.returned_on IS NULL AND l.due_on < CURDATE();

DELIMITER $$

-- ===== Functions =====
DROP FUNCTION IF EXISTS fn_observation_count$$
CREATE FUNCTION fn_observation_count(p_user INT) RETURNS INT READS SQL DATA
BEGIN
  DECLARE n INT;
  SELECT COUNT(*) INTO n FROM observations ob JOIN observation_sessions s ON s.id = ob.session_id WHERE s.user_id = p_user;
  RETURN n;
END$$

DROP FUNCTION IF EXISTS fn_average_magnitude$$
CREATE FUNCTION fn_average_magnitude(p_object INT, p_days INT) RETURNS DOUBLE READS SQL DATA
BEGIN
  DECLARE v DOUBLE;
  SELECT AVG(magnitude_estimate) INTO v FROM variable_star_estimates
  WHERE object_id = p_object AND observed_at >= NOW() - INTERVAL p_days DAY;
  RETURN v;
END$$

-- ===== Procedures =====
DROP PROCEDURE IF EXISTS sp_meteor_hourly_rate$$
CREATE PROCEDURE sp_meteor_hourly_rate(IN p_session INT)
BEGIN
  SELECT SUM(meteors) AS total_meteors, SUM(interval_minutes) AS total_minutes,
         ROUND(SUM(meteors) * 60 / NULLIF(SUM(interval_minutes), 0), 1) AS raw_hourly_rate
  FROM meteor_counts WHERE count_session_id = p_session;
END$$

DROP PROCEDURE IF EXISTS sp_lend_equipment$$
CREATE PROCEDURE sp_lend_equipment(IN p_equipment INT, IN p_club INT, IN p_borrower INT, IN p_due DATE)
BEGIN
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  START TRANSACTION;
  SELECT id FROM equipment WHERE id = p_equipment FOR UPDATE;          -- serialize lending per item
  IF EXISTS (SELECT 1 FROM equipment_loans WHERE equipment_id = p_equipment AND returned_on IS NULL) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'That item is already on loan.';
  END IF;
  INSERT INTO equipment_loans (equipment_id, club_id, borrower_id, loaned_on, due_on)
  VALUES (p_equipment, p_club, p_borrower, CURDATE(), p_due);
  COMMIT;
END$$

-- ===== Triggers =====
DROP TRIGGER IF EXISTS trg_observation_audit_update$$
CREATE TRIGGER trg_observation_audit_update AFTER UPDATE ON observations FOR EACH ROW
BEGIN
  INSERT INTO observation_audit (observation_id, session_id, object_id, action, old_rating, old_notes)
  VALUES (OLD.id, OLD.session_id, OLD.object_id, 'UPDATE', OLD.rating, OLD.notes);
END$$

DROP TRIGGER IF EXISTS trg_observation_audit_delete$$
CREATE TRIGGER trg_observation_audit_delete AFTER DELETE ON observations FOR EACH ROW
BEGIN
  INSERT INTO observation_audit (observation_id, session_id, object_id, action, old_rating, old_notes)
  VALUES (OLD.id, OLD.session_id, OLD.object_id, 'DELETE', OLD.rating, OLD.notes);
END$$

DROP TRIGGER IF EXISTS trg_loan_no_overlap$$
CREATE TRIGGER trg_loan_no_overlap BEFORE INSERT ON equipment_loans FOR EACH ROW
BEGIN
  IF EXISTS (SELECT 1 FROM equipment_loans WHERE equipment_id = NEW.equipment_id AND returned_on IS NULL) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'That item is already on loan.';
  END IF;
END$$

DROP TRIGGER IF EXISTS trg_estimate_sanity$$
CREATE TRIGGER trg_estimate_sanity BEFORE INSERT ON variable_star_estimates FOR EACH ROW
BEGIN
  DECLARE lo DOUBLE; DECLARE hi DOUBLE;
  SELECT max_mag, min_mag INTO lo, hi FROM variable_star_details WHERE object_id = NEW.object_id;
  IF NEW.magnitude_estimate < lo - 3 OR NEW.magnitude_estimate > hi + 3 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estimate is more than 3 magnitudes outside the way this star is known to vary.';
  END IF;
END$$

DELIMITER ;
