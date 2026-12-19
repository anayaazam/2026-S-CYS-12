USE cosmos;
-- Handy for the viva. Replace 1 with a real id.
SELECT * FROM v_never_observed WHERE user_id = 1 ORDER BY magnitude LIMIT 10;
SELECT * FROM v_best_sessions WHERE user_id = 1 ORDER BY avg_bortle, objects_seen DESC;
SELECT * FROM v_variable_star_latest WHERE user_id = 1;
SELECT * FROM v_club_attendance ORDER BY club, events_attended DESC;
SELECT * FROM v_overdue_loans;
SELECT fn_observation_count(1) AS my_observations;
SELECT fn_average_magnitude((SELECT id FROM sky_objects WHERE name LIKE 'Algol%'), 30) AS algol_30_day_avg;
CALL sp_meteor_hourly_rate(1);
-- CALL sp_lend_equipment(1, 1, 1, CURDATE() + INTERVAL 14 DAY);   -- second call on the same item raises an error
SELECT * FROM observation_audit ORDER BY changed_at DESC;
