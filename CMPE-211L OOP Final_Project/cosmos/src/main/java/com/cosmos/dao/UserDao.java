package com.cosmos.dao;

import com.cosmos.model.User;
import java.sql.SQLException;
import java.util.Optional;

public interface UserDao {
    Optional<User> find(String username) throws SQLException;
    Optional<String> findHash(String username) throws SQLException;
    /** Creates the user (and a default location) atomically. */
    User create(String username, String passwordHash, String role) throws SQLException;
}
