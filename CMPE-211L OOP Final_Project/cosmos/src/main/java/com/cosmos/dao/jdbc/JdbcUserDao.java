package com.cosmos.dao.jdbc;

import com.cosmos.dao.UserDao;
import com.cosmos.model.*;
import java.sql.*;
import java.util.Optional;

public class JdbcUserDao implements UserDao {
    /** Factory pattern again: role string -> right subclass. */
    private static User build(int id, String name, String role) {
        return "CLUB_ADMIN".equals(role) ? new ClubAdmin(id, name) : new Observer(id, name);
    }

    @Override public Optional<User> find(String username) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("SELECT id,username,role FROM users WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(build(rs.getInt(1), rs.getString(2), rs.getString(3))) : Optional.empty();
            }
        }
    }

    @Override public Optional<String> findHash(String username) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM users WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty(); }
        }
    }

    @Override public User create(String username, String hash, String role) throws SQLException {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO users (username,password_hash,role) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, username); ps.setString(2, hash); ps.setString(3, role);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO locations (user_id,name,latitude,longitude) VALUES (?,?,?,?)")) {
                    ps.setInt(1, id); ps.setString(2, "Home"); ps.setDouble(3, 29.35); ps.setDouble(4, 71.69);
                    ps.executeUpdate();
                }
                c.commit();
                return build(id, username, role);
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
}
