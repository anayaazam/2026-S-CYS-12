package com.cosmos.service;

import com.cosmos.dao.ClubDao;
import com.cosmos.dao.ClubDao.*;
import com.cosmos.model.User;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Module 5: clubs, events, attendance and equipment loans. Permissions come from the per-club role. */
public class ClubService {
    private final ClubDao dao;
    public ClubService(ClubDao dao) { this.dao = dao; }

    public int createClub(User u, String name) throws SQLException {
        if (name == null || name.trim().length() < 3 || name.trim().length() > 60) throw new IllegalArgumentException("Club name must be 3 to 60 characters.");
        return dao.createClub(u.getId(), name.trim());
    }
    public List<Club> allClubs() throws SQLException { return dao.findAllClubs(); }
    public List<Membership> myClubs(User u) throws SQLException { return dao.findMemberships(u.getId()); }
    public void join(User u, Club club) throws SQLException {
        if (club == null) throw new IllegalArgumentException("Pick a club first.");
        dao.join(club.id(), u.getId());
    }
    public List<Member> members(int clubId) throws SQLException { return dao.findMembers(clubId); }

    private void requireAdmin(int clubId, User u) throws SQLException {
        if (!"ADMIN".equals(dao.roleOf(clubId, u.getId()).orElse(null))) throw new IllegalStateException("Only club admins can do that.");
    }

    public void addEvent(int clubId, User u, String title, LocalDateTime when, Integer objectId) throws SQLException {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Give the event a title.");
        requireAdmin(clubId, u);
        dao.createEvent(clubId, title.trim(), when, objectId);
    }
    public List<EventRow> events(int clubId) throws SQLException { return dao.findEvents(clubId); }

    public void attend(int clubId, User u, EventRow event) throws SQLException {
        if (event == null) throw new IllegalArgumentException("Pick an event first.");
        if (dao.roleOf(clubId, u.getId()).isEmpty()) throw new IllegalStateException("Join the club first.");
        dao.markAttendance(event.id(), u.getId());
    }

    public void lend(int clubId, User admin, int equipmentId, Member borrower, LocalDate dueOn) throws SQLException {
        LocalDate today = LocalDate.now();
        if (borrower == null) throw new IllegalArgumentException("Pick who is borrowing it.");
        if (dueOn.isBefore(today)) throw new IllegalArgumentException("Due date cannot be in the past.");
        if (dueOn.isAfter(today.plusDays(90))) throw new IllegalArgumentException("Loans are limited to 90 days.");
        requireAdmin(clubId, admin);
        dao.lend(equipmentId, clubId, borrower.userId(), today, dueOn);
    }
    public List<LoanRow> loans(int clubId) throws SQLException { return dao.findLoans(clubId); }
    public void giveBack(int clubId, User admin, LoanRow loan) throws SQLException {
        if (loan == null) throw new IllegalArgumentException("Pick a loan first.");
        requireAdmin(clubId, admin);
        dao.returnLoan(loan.id(), LocalDate.now());
    }
}
