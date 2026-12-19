USE cosmos;
-- Approximate textbook values for three classic variables.
INSERT IGNORE INTO sky_objects (name,type,ra_hours,dec_deg,magnitude) VALUES
('Algol (Beta Persei)','VARIABLE',3.136,40.956,2.1),
('Mira (Omicron Ceti)','VARIABLE',2.322,-2.977,3.4),
('Delta Cephei','VARIABLE',22.486,58.415,3.9);
INSERT IGNORE INTO variable_star_details SELECT id,2.867,2.1,3.4,'Eclipsing binary' FROM sky_objects WHERE name='Algol (Beta Persei)';
INSERT IGNORE INTO variable_star_details SELECT id,332,3.4,9.3,'Long-period (Mira)' FROM sky_objects WHERE name='Mira (Omicron Ceti)';
INSERT IGNORE INTO variable_star_details SELECT id,5.366,3.5,4.4,'Cepheid' FROM sky_objects WHERE name='Delta Cephei';
