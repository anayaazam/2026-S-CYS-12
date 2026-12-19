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
