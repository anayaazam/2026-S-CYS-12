package com.cosmos.dao;

import com.cosmos.model.*;
import java.sql.SQLException;
import java.util.List;

public interface LogbookDao {
    int defaultLocationId(int userId) throws SQLException;
    /** Saves a session and all its observations in ONE transaction. Returns the new session id. */
    int saveSession(int userId, int locationId, String notes, List<ObservationEntry> entries) throws SQLException;
    List<SessionSummary> findSessions(int userId) throws SQLException;
}
