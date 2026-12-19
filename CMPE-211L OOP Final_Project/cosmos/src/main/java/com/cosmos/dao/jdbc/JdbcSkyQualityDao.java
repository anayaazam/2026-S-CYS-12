package com.cosmos.dao.jdbc;

import com.cosmos.dao.SkyQualityDao;
import com.cosmos.model.Location;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcSkyQualityDao implements SkyQualityDao {
    @Override public void addLocation(int userId, String name, double lat, double lon) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("INSERT INTO locations (user_id,name,latitude,longitude) VALUES (?,?,?,?)")) {
            ps.setInt(1, userId); ps.setString(2, name); ps.setDouble(3, lat); ps.setDouble(4, lon);
            ps.executeUpdate();
        }
    }

    @Override public List<Location> findLocations(int userId) throws SQLException {
        List<Location> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("SELECT id,name,latitude,longitude FROM locations WHERE user_id=? ORDER BY name")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new Location(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getDouble(4)));
            }
        }
        return out;
    }

    @Override public void addReading(int locationId, int bortle, Double sqm, String notes) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("INSERT INTO sky_quality_readings (location_id,reading_time,bortle_class,sqm,notes) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, locationId); ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now())); ps.setInt(3, bortle);
            if (sqm == null) ps.setNull(4, Types.DOUBLE); else ps.setDouble(4, sqm);
            ps.setString(5, notes);
            ps.executeUpdate();
        }
    }

    @Override public List<Object[]> rankSites(int userId) throws SQLException {
        List<Object[]> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT l.name, AVG(r.bortle_class), COUNT(r.id) FROM locations l JOIN sky_quality_readings r ON r.location_id = l.id "
                + "WHERE l.user_id = ? GROUP BY l.id, l.name HAVING COUNT(r.id) >= 1 ORDER BY AVG(r.bortle_class) ASC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new Object[] { rs.getString(1), rs.getDouble(2), rs.getInt(3) });
            }
        }
        return out;
    }
}
