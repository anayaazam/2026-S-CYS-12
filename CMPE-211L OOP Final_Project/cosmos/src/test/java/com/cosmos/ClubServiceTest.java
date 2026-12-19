package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.dao.ClubDao;
import com.cosmos.dao.ClubDao.*;
import com.cosmos.model.*;
import com.cosmos.service.ClubService;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ClubServiceTest {
    private final User u = new Observer(1, "x");

    /** A DAO stub (via java.lang.reflect.Proxy) that only answers roleOf. */
    private ClubService serviceWithRole(String role) {
        ClubDao dao = (ClubDao) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { ClubDao.class },
                (proxy, m, args) -> m.getName().equals("roleOf") ? Optional.ofNullable(role) : null);
        return new ClubService(dao);
    }

    @Test void clubNameValidated() { assertThrows(IllegalArgumentException.class, () -> new ClubService(null).createClub(u, "ab")); }
    @Test void plainMemberCannotAddEvents() {
        assertThrows(IllegalStateException.class, () -> serviceWithRole("MEMBER").addEvent(1, u, "Star party", LocalDateTime.now(), null));
    }
    @Test void plainMemberCannotLend() {
        var borrower = new Member(2, "bob", "MEMBER");
        assertThrows(IllegalStateException.class, () -> serviceWithRole("MEMBER").lend(1, u, 5, borrower, LocalDate.now().plusDays(7)));
    }
    @Test void loanDatesValidated() {
        var borrower = new Member(2, "bob", "MEMBER");
        var svc = serviceWithRole("ADMIN");
        assertThrows(IllegalArgumentException.class, () -> svc.lend(1, u, 5, borrower, LocalDate.now().minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> svc.lend(1, u, 5, borrower, LocalDate.now().plusDays(120)));
    }
    @Test void nonMemberCannotAttend() {
        assertThrows(IllegalStateException.class, () -> serviceWithRole(null).attend(1, u, new EventRow(1, "t", LocalDateTime.now(), null, 0)));
    }
    @Test void overdueLogic() {
        LocalDate today = LocalDate.of(2026, 12, 14);
        assertTrue(new LoanRow(1, "Scope", "bob", today.minusDays(10), today.minusDays(1), null).overdue(today));
        assertFalse(new LoanRow(1, "Scope", "bob", today.minusDays(10), today.minusDays(1), today).overdue(today)); // returned
        assertFalse(new LoanRow(1, "Scope", "bob", today, today.plusDays(3), null).overdue(today));
    }
}
