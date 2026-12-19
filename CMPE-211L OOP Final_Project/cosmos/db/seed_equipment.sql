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
