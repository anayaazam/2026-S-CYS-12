package com.cosmos.dao.jdbc;

import com.cosmos.dao.VariableStarDao;
import com.cosmos.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcVariableStarDao implements VariableStarDao {
    @Override public List<VariableStar> findAll() throws SQLException {
        List<VariableStar> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT o.id,o.name,o.ra_hours,o.dec_deg,o.magnitude,d.period_days,d.max_mag,d.min_mag "
                + "FROM sky_objects o JOIN variable_star_details d ON d.object_id = o.id ORDER BY o.name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new VariableStar(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getDouble(4),
                    rs.getDouble(5), rs.getDouble(6), rs.getDouble(7), rs.getDouble(8)));
        }
        return out;
    }

    @Override public void addEstimate(int userId, int objectId, LocalDateTime when, double magnitude, String notes) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO variable_star_estimates (user_id,object_id,observed_at,magnitude_estimate,notes) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, userId); ps.setInt(2, objectId); ps.setTimestamp(3, Timestamp.valueOf(when));
            ps.setDouble(4, magnitude); ps.setString(5, notes);
            ps.executeUpdate();
        }
    }

    @Override public List<Estimate> findEstimates(int userId, int objectId) throws SQLException {
        List<Estimate> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT observed_at, magnitude_estimate FROM variable_star_estimates WHERE user_id=? AND object_id=? ORDER BY observed_at")) {
            ps.setInt(1, userId); ps.setInt(2, objectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new Estimate(rs.getTimestamp(1).toLocalDateTime(), rs.getDouble(2)));
            }
        }
        return out;
    }
}
