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
