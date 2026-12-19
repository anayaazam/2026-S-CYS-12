package com.cosmos.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClubDao {
    record Club(int id, String name) {}
    record Membership(int clubId, String clubName, String role) {}
    record Member(int userId, String username, String role) {}
    record EventRow(int id, String title, LocalDateTime when, String target, int attending) {}
    record LoanRow(int id, String equipment, String borrower, LocalDate loanedOn, LocalDate dueOn, LocalDate returnedOn) {
        public boolean overdue(LocalDate today) { return returnedOn == null && dueOn.isBefore(today); }
    }

    int createClub(int userId, String name) throws SQLException;            // club + creator as ADMIN, one transaction
    List<Club> findAllClubs() throws SQLException;
    List<Membership> findMemberships(int userId) throws SQLException;
    void join(int clubId, int userId) throws SQLException;
    List<Member> findMembers(int clubId) throws SQLException;
    Optional<String> roleOf(int clubId, int userId) throws SQLException;
    int createEvent(int clubId, String title, LocalDateTime when, Integer objectId) throws SQLException; // event + target, one transaction
    List<EventRow> findEvents(int clubId) throws SQLException;
    void markAttendance(int eventId, int userId) throws SQLException;
    int lend(int equipmentId, int clubId, int borrowerId, LocalDate loanedOn, LocalDate dueOn) throws SQLException; // rejects double-booking
    List<LoanRow> findLoans(int clubId) throws SQLException;
    void returnLoan(int loanId, LocalDate on) throws SQLException;
}
