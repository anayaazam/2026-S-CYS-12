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
