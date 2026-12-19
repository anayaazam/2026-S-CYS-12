-- =====================================================================
-- Cosmos: complete database in ONE file (fresh install).
-- Run:  sudo mysql < db/cosmos_full.sql
-- It must be run with the mysql command-line client or Workbench's script runner,
-- because the last section uses DELIMITER.
-- It is for a FRESH database: the ALTER TABLE steps cannot be repeated.
-- To start over, first run:  sudo mysql -e "DROP DATABASE IF EXISTS cosmos;"   (this deletes all data)
-- =====================================================================

-- ===================== schema_v1.sql =====================
CREATE DATABASE IF NOT EXISTS cosmos;
USE cosmos;
CREATE TABLE IF NOT EXISTS sky_objects (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL UNIQUE,
  type ENUM('STAR','GALAXY','NEBULA','PLANET') NOT NULL,
  ra_hours DOUBLE NOT NULL CHECK (ra_hours >= 0 AND ra_hours < 24),
  dec_deg DOUBLE NOT NULL CHECK (dec_deg BETWEEN -90 AND 90),
  magnitude DOUBLE NOT NULL
);


-- ===================== seed.sql =====================
USE cosmos;
INSERT IGNORE INTO sky_objects (name,type,ra_hours,dec_deg,magnitude) VALUES
('Sirius','STAR',6.752,-16.716,-1.46),('Vega','STAR',18.616,38.784,0.03),
('Betelgeuse','STAR',5.919,7.407,0.50),('Rigel','STAR',5.242,-8.202,0.13),
('M31 Andromeda Galaxy','GALAXY',0.712,41.269,3.4),('M81 Bode''s Galaxy','GALAXY',9.926,69.065,6.9),
('M42 Orion Nebula','NEBULA',5.588,-5.391,4.0),('M1 Crab Nebula','NEBULA',5.575,22.015,8.4),
('M57 Ring Nebula','NEBULA',18.893,33.029,8.8);


-- ===================== schema_v2.sql =====================
USE cosmos;
-- Phase 2: room for the OpenNGC catalog (star clusters, catalog ids, constellation).
ALTER TABLE sky_objects
  MODIFY type ENUM('STAR','GALAXY','NEBULA','PLANET','CLUSTER') NOT NULL,
  ADD COLUMN catalog_id VARCHAR(20) NULL,
  ADD COLUMN constellation CHAR(3) NULL,
  ADD UNIQUE KEY uq_sky_catalog_id (catalog_id),
  ADD INDEX idx_sky_type_mag (type, magnitude);

-- Link the hand-seeded objects to their catalog ids so the import updates them instead of duplicating them.
UPDATE sky_objects SET catalog_id = 'NGC0224' WHERE name = 'M31 Andromeda Galaxy';
UPDATE sky_objects SET catalog_id = 'NGC3031' WHERE name LIKE 'M81%';
UPDATE sky_objects SET catalog_id = 'NGC1976' WHERE name = 'M42 Orion Nebula';
UPDATE sky_objects SET catalog_id = 'NGC1952' WHERE name = 'M1 Crab Nebula';
UPDATE sky_objects SET catalog_id = 'NGC6720' WHERE name = 'M57 Ring Nebula';


-- ===================== schema_v3.sql =====================
USE cosmos;
-- Phase 3: equipment. Supertype table + one subtype table per kind (no sparse columns).
CREATE TABLE IF NOT EXISTS equipment (
  id INT AUTO_INCREMENT PRIMARY KEY,
  kind ENUM('TELESCOPE','EYEPIECE','MOUNT') NOT NULL,
  name VARCHAR(80) NOT NULL UNIQUE,
  brand VARCHAR(60) NOT NULL
);
CREATE TABLE IF NOT EXISTS telescopes (
  equipment_id INT PRIMARY KEY,
  aperture_mm DOUBLE NOT NULL CHECK (aperture_mm > 0),
  focal_length_mm DOUBLE NOT NULL CHECK (focal_length_mm > 0),
  weight_kg DOUBLE NOT NULL CHECK (weight_kg > 0),
  FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS eyepieces (
  equipment_id INT PRIMARY KEY,
  focal_length_mm DOUBLE NOT NULL CHECK (focal_length_mm > 0),
  apparent_fov_deg DOUBLE NOT NULL CHECK (apparent_fov_deg BETWEEN 20 AND 120),
  FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS mounts (
  equipment_id INT PRIMARY KEY,
  payload_kg DOUBLE NOT NULL CHECK (payload_kg > 0),
  FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE CASCADE
);


-- ===================== seed_equipment.sql =====================
USE cosmos;
INSERT IGNORE INTO equipment (kind,name,brand) VALUES
('TELESCOPE','200mm f/5 Dobsonian','Generic'),('TELESCOPE','80mm f/11 Refractor','Generic'),
('EYEPIECE','25mm Plossl','Generic'),('EYEPIECE','10mm Plossl','Generic'),('EYEPIECE','4mm Planetary','Generic'),('EYEPIECE','40mm Wide','Generic'),
('MOUNT','Light Alt-Az Mount','Generic'),('MOUNT','Heavy Equatorial Mount','Generic');
INSERT IGNORE INTO telescopes SELECT id,200,1000,9.5 FROM equipment WHERE name='200mm f/5 Dobsonian';
INSERT IGNORE INTO telescopes SELECT id,80,900,3.2 FROM equipment WHERE name='80mm f/11 Refractor';
INSERT IGNORE INTO eyepieces SELECT id,25,52 FROM equipment WHERE name='25mm Plossl';
INSERT IGNORE INTO eyepieces SELECT id,10,52 FROM equipment WHERE name='10mm Plossl';
INSERT IGNORE INTO eyepieces SELECT id,4,58 FROM equipment WHERE name='4mm Planetary';
INSERT IGNORE INTO eyepieces SELECT id,40,68 FROM equipment WHERE name='40mm Wide';
INSERT IGNORE INTO mounts SELECT id,5 FROM equipment WHERE name='Light Alt-Az Mount';
INSERT IGNORE INTO mounts SELECT id,18 FROM equipment WHERE name='Heavy Equatorial Mount';


-- ===================== schema_v4.sql =====================
USE cosmos;
-- Phase 4: accounts, locations and the observation logbook.
CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(40) NOT NULL UNIQUE,
  password_hash CHAR(60) NOT NULL,
  role ENUM('OBSERVER','CLUB_ADMIN') NOT NULL DEFAULT 'OBSERVER',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS locations (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  name VARCHAR(80) NOT NULL,
  latitude DOUBLE NOT NULL CHECK (latitude BETWEEN -90 AND 90),
  longitude DOUBLE NOT NULL CHECK (longitude BETWEEN -180 AND 180),
  bortle_class TINYINT NULL CHECK (bortle_class BETWEEN 1 AND 9),
  UNIQUE (user_id, name),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS observation_sessions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  location_id INT NOT NULL,
  started_at DATETIME NOT NULL,
  notes VARCHAR(255) NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE RESTRICT,
  INDEX idx_sessions_user_time (user_id, started_at)
);
CREATE TABLE IF NOT EXISTS observations (
  id INT AUTO_INCREMENT PRIMARY KEY,
  session_id INT NOT NULL,
  object_id INT NOT NULL,
  rating TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  notes VARCHAR(255) NULL,
  UNIQUE (session_id, object_id),
  FOREIGN KEY (session_id) REFERENCES observation_sessions(id) ON DELETE CASCADE,
  FOREIGN KEY (object_id) REFERENCES sky_objects(id) ON DELETE RESTRICT
);


-- ===================== schema_v5.sql =====================
USE cosmos;
-- Phase 5: light-pollution readings per location.
CREATE TABLE IF NOT EXISTS sky_quality_readings (
  id INT AUTO_INCREMENT PRIMARY KEY,
  location_id INT NOT NULL,
  reading_time DATETIME NOT NULL,
  bortle_class TINYINT NOT NULL CHECK (bortle_class BETWEEN 1 AND 9),
  sqm DOUBLE NULL CHECK (sqm BETWEEN 15 AND 23),
  notes VARCHAR(255) NULL,
  FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE CASCADE,
  INDEX idx_readings_location_bortle (location_id, bortle_class)
);


-- ===================== schema_v6.sql =====================
USE cosmos;
-- Phase 6: variable stars and user brightness estimates.
ALTER TABLE sky_objects
  MODIFY type ENUM('STAR','GALAXY','NEBULA','PLANET','CLUSTER','VARIABLE') NOT NULL;
CREATE TABLE IF NOT EXISTS variable_star_details (
  object_id INT PRIMARY KEY,
  period_days DOUBLE NOT NULL CHECK (period_days > 0),
  max_mag DOUBLE NOT NULL,   -- brightest (smaller number)
  min_mag DOUBLE NOT NULL,   -- faintest
  var_type VARCHAR(30) NOT NULL,
  CHECK (min_mag >= max_mag),
  FOREIGN KEY (object_id) REFERENCES sky_objects(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS variable_star_estimates (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  object_id INT NOT NULL,
  observed_at DATETIME NOT NULL,
  magnitude_estimate DOUBLE NOT NULL CHECK (magnitude_estimate BETWEEN -2 AND 20),
  notes VARCHAR(255) NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (object_id) REFERENCES variable_star_details(object_id) ON DELETE RESTRICT,
  INDEX idx_estimates_user_star_time (user_id, object_id, observed_at)
);


-- ===================== seed_variable.sql =====================
USE cosmos;
-- Approximate textbook values for three classic variables.
INSERT IGNORE INTO sky_objects (name,type,ra_hours,dec_deg,magnitude) VALUES
('Algol (Beta Persei)','VARIABLE',3.136,40.956,2.1),
('Mira (Omicron Ceti)','VARIABLE',2.322,-2.977,3.4),
('Delta Cephei','VARIABLE',22.486,58.415,3.9);
INSERT IGNORE INTO variable_star_details SELECT id,2.867,2.1,3.4,'Eclipsing binary' FROM sky_objects WHERE name='Algol (Beta Persei)';
INSERT IGNORE INTO variable_star_details SELECT id,332,3.4,9.3,'Long-period (Mira)' FROM sky_objects WHERE name='Mira (Omicron Ceti)';
INSERT IGNORE INTO variable_star_details SELECT id,5.366,3.5,4.4,'Cepheid' FROM sky_objects WHERE name='Delta Cephei';


-- ===================== schema_v7.sql =====================
USE cosmos;
-- Phase 7: meteor showers and counting sessions.
CREATE TABLE IF NOT EXISTS meteor_showers (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(40) NOT NULL UNIQUE,
  peak_month TINYINT NOT NULL CHECK (peak_month BETWEEN 1 AND 12),
  peak_day TINYINT NOT NULL CHECK (peak_day BETWEEN 1 AND 31),
  zhr INT NOT NULL CHECK (zhr > 0),
  radiant_ra_hours DOUBLE NOT NULL CHECK (radiant_ra_hours >= 0 AND radiant_ra_hours < 24),
  radiant_dec_deg DOUBLE NOT NULL CHECK (radiant_dec_deg BETWEEN -90 AND 90)
);
CREATE TABLE IF NOT EXISTS meteor_count_sessions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  shower_id INT NOT NULL,
  location_id INT NOT NULL,
  started_at DATETIME NOT NULL,
  limiting_mag DOUBLE NOT NULL CHECK (limiting_mag BETWEEN 3 AND 7.5),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (shower_id) REFERENCES meteor_showers(id) ON DELETE RESTRICT,
  FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS meteor_counts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  count_session_id INT NOT NULL,
  interval_minutes INT NOT NULL CHECK (interval_minutes BETWEEN 1 AND 60),
  meteors INT NOT NULL CHECK (meteors >= 0),
  FOREIGN KEY (count_session_id) REFERENCES meteor_count_sessions(id) ON DELETE CASCADE,
  INDEX idx_counts_session (count_session_id)
);


-- ===================== seed_meteors.sql =====================
USE cosmos;
-- Approximate peak dates, peak ZHR and radiant positions for seven annual showers.
INSERT IGNORE INTO meteor_showers (name,peak_month,peak_day,zhr,radiant_ra_hours,radiant_dec_deg) VALUES
('Quadrantids',1,3,110,15.3,49),('Lyrids',4,22,18,18.1,34),('Perseids',8,12,100,3.1,58),
('Orionids',10,21,20,6.3,16),('Leonids',11,17,15,10.1,22),('Geminids',12,14,150,7.5,33),('Ursids',12,22,10,14.5,76);


-- ===================== schema_v8.sql =====================
USE cosmos;
-- Phase 8: astronomy clubs, events, attendance and equipment loans.
CREATE TABLE IF NOT EXISTS clubs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(60) NOT NULL UNIQUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
-- Many-to-many between users and clubs, with a per-club role.
CREATE TABLE IF NOT EXISTS club_members (
  club_id INT NOT NULL,
  user_id INT NOT NULL,
  role ENUM('MEMBER','ADMIN') NOT NULL DEFAULT 'MEMBER',
  joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (club_id, user_id),
  FOREIGN KEY (club_id) REFERENCES clubs(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS club_events (
  id INT AUTO_INCREMENT PRIMARY KEY,
  club_id INT NOT NULL,
  title VARCHAR(100) NOT NULL,
  event_time DATETIME NOT NULL,
  FOREIGN KEY (club_id) REFERENCES clubs(id) ON DELETE CASCADE,
  INDEX idx_events_club_time (club_id, event_time)
);
CREATE TABLE IF NOT EXISTS event_targets (
  event_id INT NOT NULL,
  object_id INT NOT NULL,
  PRIMARY KEY (event_id, object_id),
  FOREIGN KEY (event_id) REFERENCES club_events(id) ON DELETE CASCADE,
  FOREIGN KEY (object_id) REFERENCES sky_objects(id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS event_attendance (
  event_id INT NOT NULL,
  user_id INT NOT NULL,
  PRIMARY KEY (event_id, user_id),
  FOREIGN KEY (event_id) REFERENCES club_events(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS equipment_loans (
  id INT AUTO_INCREMENT PRIMARY KEY,
  equipment_id INT NOT NULL,
  club_id INT NOT NULL,
  borrower_id INT NOT NULL,
  loaned_on DATE NOT NULL,
  due_on DATE NOT NULL,
  returned_on DATE NULL,
  CHECK (due_on >= loaned_on),
  FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE RESTRICT,
  FOREIGN KEY (club_id) REFERENCES clubs(id) ON DELETE CASCADE,
  FOREIGN KEY (borrower_id) REFERENCES users(id) ON DELETE RESTRICT,
  INDEX idx_loans_equipment_returned (equipment_id, returned_on)
);


-- ===================== schema_v9.sql =====================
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

