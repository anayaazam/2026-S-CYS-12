package com.cosmos.dao.jdbc;

import com.cosmos.dao.LogbookDao;
import com.cosmos.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcLogbookDao implements LogbookDao {
    @Override public int defaultLocationId(int userId) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("SELECT id FROM locations WHERE user_id=? ORDER BY id LIMIT 1")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("User has no location.");
                return rs.getInt(1);
            }
        }
    }

    @Override public int saveSession(int userId, int locationId, String notes, List<ObservationEntry> entries) throws SQLException {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false); // transaction: session + every observation, or nothing
            try {
                int sessionId;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO observation_sessions (user_id,location_id,started_at,notes) VALUES (?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId); ps.setInt(2, locationId);
                    ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now())); ps.setString(4, notes);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); sessionId = k.getInt(1); }
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO observations (session_id,object_id,rating,notes) VALUES (?,?,?,?)")) {
                    for (ObservationEntry e : entries) {
                        ps.setInt(1, sessionId); ps.setInt(2, e.objectId()); ps.setInt(3, e.rating()); ps.setString(4, e.notes());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
                return sessionId;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    @Override public List<SessionSummary> findSessions(int userId) throws SQLException {
        List<SessionSummary> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT s.id, s.started_at, l.name, COUNT(o.id) FROM observation_sessions s "
                + "JOIN locations l ON l.id = s.location_id LEFT JOIN observations o ON o.session_id = s.id "
                + "WHERE s.user_id = ? GROUP BY s.id, s.started_at, l.name ORDER BY s.started_at DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new SessionSummary(rs.getInt(1), rs.getTimestamp(2).toLocalDateTime(), rs.getString(3), rs.getInt(4)));
            }
        }
        return out;
    }
}
