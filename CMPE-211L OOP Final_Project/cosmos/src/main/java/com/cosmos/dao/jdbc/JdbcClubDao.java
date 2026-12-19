package com.cosmos.dao.jdbc;

import com.cosmos.dao.ClubDao;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcClubDao implements ClubDao {
    @Override public int createClub(int userId, String name) throws SQLException {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO clubs (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, name); ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO club_members (club_id,user_id,role) VALUES (?,?,'ADMIN')")) {
                    ps.setInt(1, id); ps.setInt(2, userId); ps.executeUpdate();
                }
                c.commit();
                return id;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    @Override public List<Club> findAllClubs() throws SQLException {
        List<Club> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("SELECT id,name FROM clubs ORDER BY name"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new Club(rs.getInt(1), rs.getString(2)));
        }
        return out;
    }

    @Override public List<Membership> findMemberships(int userId) throws SQLException {
        List<Membership> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT c.id, c.name, m.role FROM club_members m JOIN clubs c ON c.id = m.club_id WHERE m.user_id = ? ORDER BY c.name")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(new Membership(rs.getInt(1), rs.getString(2), rs.getString(3))); }
        }
        return out;
    }

    @Override public void join(int clubId, int userId) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("INSERT INTO club_members (club_id,user_id) VALUES (?,?)")) {
            ps.setInt(1, clubId); ps.setInt(2, userId); ps.executeUpdate();
        }
    }

    @Override public List<Member> findMembers(int clubId) throws SQLException {
        List<Member> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT u.id, u.username, m.role FROM club_members m JOIN users u ON u.id = m.user_id WHERE m.club_id = ? ORDER BY u.username")) {
            ps.setInt(1, clubId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(new Member(rs.getInt(1), rs.getString(2), rs.getString(3))); }
        }
        return out;
    }

    @Override public Optional<String> roleOf(int clubId, int userId) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("SELECT role FROM club_members WHERE club_id=? AND user_id=?")) {
            ps.setInt(1, clubId); ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty(); }
        }
    }

    @Override public int createEvent(int clubId, String title, LocalDateTime when, Integer objectId) throws SQLException {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO club_events (club_id,title,event_time) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, clubId); ps.setString(2, title); ps.setTimestamp(3, Timestamp.valueOf(when)); ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                }
                if (objectId != null) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT INTO event_targets (event_id,object_id) VALUES (?,?)")) {
                        ps.setInt(1, id); ps.setInt(2, objectId); ps.executeUpdate();
                    }
                }
                c.commit();
                return id;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    @Override public List<EventRow> findEvents(int clubId) throws SQLException {
        List<EventRow> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT e.id, e.title, e.event_time, o.name, COUNT(DISTINCT a.user_id) FROM club_events e "
                + "LEFT JOIN event_targets t ON t.event_id = e.id LEFT JOIN sky_objects o ON o.id = t.object_id "
                + "LEFT JOIN event_attendance a ON a.event_id = e.id WHERE e.club_id = ? "
                + "GROUP BY e.id, e.title, e.event_time, o.name ORDER BY e.event_time DESC")) {
            ps.setInt(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new EventRow(rs.getInt(1), rs.getString(2), rs.getTimestamp(3).toLocalDateTime(), rs.getString(4), rs.getInt(5)));
            }
        }
        return out;
    }

    @Override public void markAttendance(int eventId, int userId) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("INSERT IGNORE INTO event_attendance (event_id,user_id) VALUES (?,?)")) {
            ps.setInt(1, eventId); ps.setInt(2, userId); ps.executeUpdate();
        }
    }

    @Override public int lend(int equipmentId, int clubId, int borrowerId, LocalDate loanedOn, LocalDate dueOn) throws SQLException {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                // Lock the equipment row so two admins cannot lend the same item at the same moment.
                try (PreparedStatement ps = c.prepareStatement("SELECT id FROM equipment WHERE id=? FOR UPDATE")) {
                    ps.setInt(1, equipmentId);
                    try (ResultSet rs = ps.executeQuery()) { if (!rs.next()) throw new SQLException("Unknown equipment."); }
                }
                try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM equipment_loans WHERE equipment_id=? AND returned_on IS NULL")) {
                    ps.setInt(1, equipmentId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) { c.rollback(); throw new IllegalStateException("That item is already on loan."); }
                    }
                }
                int id;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO equipment_loans (equipment_id,club_id,borrower_id,loaned_on,due_on) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, equipmentId); ps.setInt(2, clubId); ps.setInt(3, borrowerId);
                    ps.setDate(4, Date.valueOf(loanedOn)); ps.setDate(5, Date.valueOf(dueOn)); ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                }
                c.commit();
                return id;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    @Override public List<LoanRow> findLoans(int clubId) throws SQLException {
        List<LoanRow> out = new ArrayList<>();
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT l.id, e.name, u.username, l.loaned_on, l.due_on, l.returned_on FROM equipment_loans l "
                + "JOIN equipment e ON e.id = l.equipment_id JOIN users u ON u.id = l.borrower_id WHERE l.club_id = ? ORDER BY l.loaned_on DESC, l.id DESC")) {
            ps.setInt(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date back = rs.getDate(6);
                    out.add(new LoanRow(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDate(4).toLocalDate(), rs.getDate(5).toLocalDate(), back == null ? null : back.toLocalDate()));
                }
            }
        }
        return out;
    }

    @Override public void returnLoan(int loanId, LocalDate on) throws SQLException {
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement("UPDATE equipment_loans SET returned_on=? WHERE id=? AND returned_on IS NULL")) {
            ps.setDate(1, Date.valueOf(on)); ps.setInt(2, loanId); ps.executeUpdate();
        }
    }
}
