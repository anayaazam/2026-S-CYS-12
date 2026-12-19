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
