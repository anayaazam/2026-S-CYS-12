package com.cosmos.dao.jdbc;

import com.cosmos.dao.MeteorDao;
import com.cosmos.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcMeteorDao implements MeteorDao {
    @Override public List<Shower> findShowers() throws SQLException {
        List<Shower> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT id,name,peak_month,peak_day,zhr,radiant_ra_hours,radiant_dec_deg FROM meteor_showers ORDER BY peak_month, peak_day");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new Shower(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getInt(5), rs.getDouble(6), rs.getDouble(7)));
        }
        return out;
    }

    @Override public int startSession(int userId, int showerId, int locationId, double limitingMag) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO meteor_count_sessions (user_id,shower_id,location_id,started_at,limiting_mag) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId); ps.setInt(2, showerId); ps.setInt(3, locationId);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now())); ps.setDouble(5, limitingMag);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }

    @Override public void addCount(int sessionId, int minutes, int meteors) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("INSERT INTO meteor_counts (count_session_id,interval_minutes,meteors) VALUES (?,?,?)")) {
            ps.setInt(1, sessionId); ps.setInt(2, minutes); ps.setInt(3, meteors);
            ps.executeUpdate();
        }
    }

    @Override public MeteorSession loadSession(int sessionId) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT s.id, s.started_at, s.limiting_mag, l.latitude, l.longitude, sh.name, sh.zhr, sh.radiant_ra_hours, sh.radiant_dec_deg "
                + "FROM meteor_count_sessions s JOIN locations l ON l.id = s.location_id JOIN meteor_showers sh ON sh.id = s.shower_id WHERE s.id = ?")) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Session not found.");
                return new MeteorSession(rs.getInt(1), rs.getTimestamp(2).toLocalDateTime(), rs.getDouble(3), rs.getDouble(4), rs.getDouble(5),
                        rs.getString(6), rs.getInt(7), rs.getDouble(8), rs.getDouble(9));
            }
        }
    }

    @Override public List<MeteorCount> findCounts(int sessionId) throws SQLException {
        List<MeteorCount> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("SELECT interval_minutes, meteors FROM meteor_counts WHERE count_session_id=? ORDER BY id")) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(new MeteorCount(rs.getInt(1), rs.getInt(2))); }
        }
        return out;
    }
}
