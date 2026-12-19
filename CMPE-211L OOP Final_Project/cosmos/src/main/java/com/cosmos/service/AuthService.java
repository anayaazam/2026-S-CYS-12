package com.cosmos.service;

import com.cosmos.dao.UserDao;
import com.cosmos.exception.AuthException;
import com.cosmos.model.User;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {
    private final UserDao dao;
    public AuthService(UserDao dao) { this.dao = dao; }

    public User register(String username, String password) throws SQLException {
        if (username == null || !username.matches("[A-Za-z0-9_]{3,20}"))
            throw new AuthException("Username must be 3-20 letters, digits or underscores.");
        if (password == null || password.length() < 8) throw new AuthException("Password must be at least 8 characters.");
        if (dao.find(username).isPresent()) throw new AuthException("That username is taken.");
        return dao.create(username, BCrypt.hashpw(password, BCrypt.gensalt()), "OBSERVER");
    }

    public User login(String username, String password) throws SQLException {
        AuthException bad = new AuthException("Wrong username or password."); // same message either way
        String hash = dao.findHash(username).orElseThrow(() -> bad);
        if (!BCrypt.checkpw(password, hash)) throw bad;
        return dao.find(username).orElseThrow(() -> bad);
    }
}
