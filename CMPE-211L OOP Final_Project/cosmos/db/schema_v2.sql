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
