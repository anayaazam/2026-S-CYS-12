USE cosmos;
INSERT IGNORE INTO sky_objects (name,type,ra_hours,dec_deg,magnitude) VALUES
('Sirius','STAR',6.752,-16.716,-1.46),('Vega','STAR',18.616,38.784,0.03),
('Betelgeuse','STAR',5.919,7.407,0.50),('Rigel','STAR',5.242,-8.202,0.13),
('M31 Andromeda Galaxy','GALAXY',0.712,41.269,3.4),('M81 Bode''s Galaxy','GALAXY',9.926,69.065,6.9),
('M42 Orion Nebula','NEBULA',5.588,-5.391,4.0),('M1 Crab Nebula','NEBULA',5.575,22.015,8.4),
('M57 Ring Nebula','NEBULA',18.893,33.029,8.8);
