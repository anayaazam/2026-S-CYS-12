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
