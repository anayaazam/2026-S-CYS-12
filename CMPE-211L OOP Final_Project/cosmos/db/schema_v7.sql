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
