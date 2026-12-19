package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.dao.UserDao;
import com.cosmos.exception.AuthException;
import com.cosmos.model.*;
import com.cosmos.model.Observer;
import com.cosmos.service.AuthService;
import java.util.*;
import org.junit.jupiter.api.Test;

class AuthServiceTest {
    /** In-memory stand-in, which is exactly why the DAO is an interface. */
    static class FakeDao implements UserDao {
        final Map<String, String> hashes = new HashMap<>();
        public Optional<User> find(String u) { return hashes.containsKey(u) ? Optional.of(new Observer(1, u)) : Optional.empty(); }
        public Optional<String> findHash(String u) { return Optional.ofNullable(hashes.get(u)); }
        public User create(String u, String h, String r) { hashes.put(u, h); return new Observer(1, u); }
    }

    @Test void registerThenLogin() throws Exception {
        FakeDao dao = new FakeDao(); AuthService a = new AuthService(dao);
        a.register("stargazer", "longenough1");
        assertNotEquals("longenough1", dao.hashes.get("stargazer")); // stored hashed
        assertEquals("stargazer", a.login("stargazer", "longenough1").getUsername());
    }
    @Test void wrongPasswordRejected() throws Exception {
        AuthService a = new AuthService(new FakeDao());
        a.register("stargazer", "longenough1");
        assertThrows(AuthException.class, () -> a.login("stargazer", "nope"));
        assertThrows(AuthException.class, () -> a.login("ghost", "longenough1"));
    }
    @Test void weakInputRejected() {
        AuthService a = new AuthService(new FakeDao());
        assertThrows(AuthException.class, () -> a.register("ab", "longenough1"));
        assertThrows(AuthException.class, () -> a.register("stargazer", "short"));
    }
    @Test void adminCanManageClubs() { assertTrue(new ClubAdmin(2, "boss").canManageClubs()); assertFalse(new Observer(3, "x").canManageClubs()); }
}
