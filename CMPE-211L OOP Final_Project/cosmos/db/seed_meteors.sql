USE cosmos;
-- Approximate peak dates, peak ZHR and radiant positions for seven annual showers.
INSERT IGNORE INTO meteor_showers (name,peak_month,peak_day,zhr,radiant_ra_hours,radiant_dec_deg) VALUES
('Quadrantids',1,3,110,15.3,49),('Lyrids',4,22,18,18.1,34),('Perseids',8,12,100,3.1,58),
('Orionids',10,21,20,6.3,16),('Leonids',11,17,15,10.1,22),('Geminids',12,14,150,7.5,33),('Ursids',12,22,10,14.5,76);
