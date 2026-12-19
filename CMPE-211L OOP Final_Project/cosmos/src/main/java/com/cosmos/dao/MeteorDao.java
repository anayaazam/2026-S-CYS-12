package com.cosmos.dao;

import com.cosmos.model.*;
import java.sql.SQLException;
import java.util.List;

public interface MeteorDao {
    List<Shower> findShowers() throws SQLException;
    int startSession(int userId, int showerId, int locationId, double limitingMag) throws SQLException;
    void addCount(int sessionId, int minutes, int meteors) throws SQLException;
    MeteorSession loadSession(int sessionId) throws SQLException;
    List<MeteorCount> findCounts(int sessionId) throws SQLException;
}
